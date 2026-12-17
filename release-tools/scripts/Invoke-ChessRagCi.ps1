#requires -Version 7.4

[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$SourceCommit,
    [string]$ReviewBase,
    [Parameter(Mandatory)][string]$WorkRoot,
    [string[]]$CacheRepository = @(),
    [switch]$SharedGovernance
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
. "$PSScriptRoot/ReleaseWorkspace.ps1"
$workspace = Get-ChessReleaseWorkspace -ScriptDirectory $PSScriptRoot
$checkout = $workspace.ProjectRoot
$work = Assert-ChessExternalDirectory -Path $WorkRoot -ProjectRoot $checkout -MustBeFresh
$proof = Join-Path $work 'artifacts'
$receipts = Join-Path $proof 'surefire'
$runtime = Join-Path $work 'langgraph'
$probeTemp = Join-Path $work 'jvm'
$null = New-Item -ItemType Directory -Path $receipts, $runtime, $probeTemp -Force

function Assert-Exit([int]$ExitCode, [string]$Step) {
    if ($ExitCode -ne 0) { throw "$Step failed with exit code $ExitCode. See the run artifacts." }
}

function Invoke-Checkpoint([string]$Mode, [string]$Path, [string[]]$Previous = @()) {
    & node (Join-Path $runtime 'pilot.mjs') $Mode $classpath $checkout $plan $receipts $Path @Previous *> "$Path.log"
    $code = $LASTEXITCODE
    if (!(Test-Path -LiteralPath $Path -PathType Leaf)) { Assert-Exit 1 'LangGraph checkpoint' }
    $result = Get-Content -LiteralPath $Path -Raw | ConvertFrom-Json
    if ($code -ne 0 -and !($code -eq 2 -and $result.status -ceq 'NEEDS_REVIEW')) {
        Assert-Exit $code "LangGraph $($result.status)"
    }
    return $result
}

$record = $null
$review = $null
Push-Location -LiteralPath $checkout
try {
    $head = (git rev-parse --verify HEAD).Trim()
    Assert-Exit $LASTEXITCODE 'Source identity'
    if ($SourceCommit -cnotmatch '^[a-f0-9]{40}$' -or $head -cne $SourceCommit) { throw 'Unexpected RAG source commit.' }
    if ([string]::IsNullOrWhiteSpace($ReviewBase) -or $ReviewBase -cmatch '^0{40}$') {
        $parents = (git show -s --format=%P HEAD).Trim()
        Assert-Exit $LASTEXITCODE 'Review base'
        $ReviewBase = if ($parents) { ($parents -split ' ')[0] } else { $head }
    }
    if ($ReviewBase -cnotmatch '^[a-f0-9]{40}$') { throw 'RAG review base must be a full lowercase commit SHA.' }
    git merge-base --is-ancestor $ReviewBase $head
    Assert-Exit $LASTEXITCODE 'Review base ancestry'

    $run = [guid]::NewGuid().ToString('N')
    $plan = Join-Path $proof 'plan.yaml'
    $record = [ordered]@{
        sourceCommit = $head
        reviewBase = $ReviewBase
        executionId = $run
        githubRunId = $env:GITHUB_RUN_ID
        githubRunAttempt = $env:GITHUB_RUN_ATTEMPT
        verdict = 'ERROR'
    }
    $maven = @(& "$PSScriptRoot/New-ChessMavenArguments.ps1" -WorkRoot $work -CacheRepository $CacheRepository)
    & mvn @maven -B -ntp -pl release-tools -am compile *> (Join-Path $proof 'build.log')
    Assert-Exit $LASTEXITCODE 'Release tools build'
    $classpath = Get-ChessReleaseClasspath -ModuleRoot $workspace.ModuleRoot

    $guidance = Join-Path $proof 'guidance.txt'
    & java -cp $classpath ro.atf.chess.release.rag.ReleaseRag --ci-plan $checkout $ReviewBase $run $plan > $guidance 2> (Join-Path $proof 'plan-error.log')
    Assert-Exit $LASTEXITCODE 'RAG plan'
    $label = 'JVM_SELECTOR | '
    $selection = @(Get-Content -LiteralPath $guidance -Encoding utf8 | Where-Object { $_.StartsWith($label) })
    if ($selection.Count -ne 1) { throw 'RAG must emit one JVM selector.' }
    $selector = $selection[0].Substring($label.Length)
    $planHash = (Get-FileHash -LiteralPath $plan -Algorithm SHA256).Hash.ToLowerInvariant()
    $record.planSha256 = $planHash

    foreach ($file in 'package.json', 'package-lock.json', 'pilot.mjs') {
        Copy-Item -LiteralPath (Join-Path $workspace.ModuleRoot "langgraph/$file") -Destination $runtime
    }
    & npm --prefix $runtime ci --ignore-scripts --no-audit --no-fund *> (Join-Path $proof 'langgraph-install.log')
    Assert-Exit $LASTEXITCODE 'LangGraph dependency install'
    $start = Join-Path $proof 'langgraph-start.json'
    $finish = Join-Path $proof 'langgraph-final.json'
    $null = Invoke-Checkpoint 'ci-start' $start

    $testExit = 0
    if ($selector) {
        # Source review runs receipt validators with local fixtures. Publication requires its own bundle.
        $probeArgs = @(
            ('-DargLine=-Djava.io.tmpdir="{0}"' -f $probeTemp),
            "-Dtest=$selector", '-Dsurefire.failIfNoSpecifiedTests=false',
            '-DexcludedGroups=external-receipt',
            "-Dchess.preflight.commit=$head", "-Dchess.preflight.runId=$run", "-Dchess.rag.planSha256=$planHash",
            "-Dchess.extent=$proof/components.html"
        )
        $clock = [Diagnostics.Stopwatch]::StartNew()
        & mvn @maven -B -ntp -pl atf-tests -am clean test @probeArgs *> (Join-Path $proof 'components.log')
        $testExit = $LASTEXITCODE
        $record.ragJvmMilliseconds = $clock.ElapsedMilliseconds
        $reports = Join-Path $checkout 'atf-tests/target/surefire-reports'
        if (Test-Path -LiteralPath $reports -PathType Container) {
            Get-ChildItem -LiteralPath $reports -Filter 'TEST-*.xml' -File | Copy-Item -Destination $receipts
        }
    }

    $review = Invoke-Checkpoint 'ci-resume' $finish -Previous @($start)
    $record.verdict = $review.status
    Assert-Exit $testExit 'Selected JVM checks'
    $unverified = @($review.evidence.PSObject.Properties | Where-Object { $_.Value.status -cnotin @('OBSERVED', 'REVALIDATED') })
    if ($unverified.Count -ne 0 -or $review.status -cnotin @('RECEIPTS_MATCHED', 'NO_JVM_CHECKS', 'NEEDS_REVIEW')) {
        throw 'LangGraph did not verify all planned receipts.'
    }
    if ($review.governanceReusePilot) {
        & java -cp $classpath ro.atf.chess.release.rag.ReleaseRag --ci-reuse $checkout $plan $receipts $finish > (Join-Path $proof 'governance-reuse.yaml') 2> (Join-Path $proof 'governance-reuse-error.log')
        Assert-Exit $LASTEXITCODE 'Governance receipt reuse pilot'
        $record.governanceReuse = $review.governanceReusePilot
    }
    if ($SharedGovernance) {
        if (!$record.governanceReuse) { throw 'The shared governance run needs its authenticated documentation receipt.' }
        $supplement = Join-Path $proof 'governance-supplement'
        $null = New-Item -ItemType Directory -Path $supplement
        $identity = @("-Dchess.ci.commit=$head", "-Dchess.extent=$supplement/extent.html",
            ('-DargLine=-Djava.io.tmpdir="{0}"' -f $probeTemp))
        $clock = [Diagnostics.Stopwatch]::StartNew()
        & mvn @maven -B -ntp -pl atf-tests -am clean test '-Dtest=ChessGovernanceAfterRagSuite' `
            '-Dsurefire.failIfNoSpecifiedTests=false' @identity *> "$supplement/maven.log"
        Assert-Exit $LASTEXITCODE 'Governance supplement'
        $record.governanceSupplementMilliseconds = $clock.ElapsedMilliseconds
        $native = @(Get-ChildItem (Join-Path $checkout 'atf-tests/target/surefire-reports/TEST-*.xml') -File)
        if (!$native.Count -or ($native.Name -contains "TEST-$($record.governanceReuse).xml") -or
                !(Test-Path -LiteralPath "$supplement/extent.html" -PathType Leaf)) {
            throw 'The governance supplement must run all other governed tests and produce its own evidence.'
        }
        $native | Copy-Item -Destination $supplement
        $record.governanceSharedInvocations = 1
        Write-Output "Shared governance passed with one execution of $($record.governanceReuse)."
    }
} finally {
    if ($record) {
        $record | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $proof 'execution.json') -Encoding utf8
        if ($env:GITHUB_STEP_SUMMARY) {
            @(
                '## RAG source review',
                '',
                ('- Source commit — ' + $record.sourceCommit),
                ('- Review base — ' + $record.reviewBase),
                ('- LangGraph verdict — ' + $record.verdict),
                ('- Planned JVM classes — ' + @($review.planChecks | Where-Object { $_ }).Count),
                ('- Unmapped paths — ' + @($review.needsReview | Where-Object { $_ }).Count),
                ('- Separate checks — ' + @($review.separateChecks | Where-Object { $_ }).Count),
                ('- Platform checks — ' + @($review.requiredUi | Where-Object { $_ }).Count),
                ('- Governance reuse pilot — ' + ($record.governanceReuse ?? 'not selected')),
                '',
                'The run artifact contains the citations, exact plan, native reports and both checkpoints. Release qualification has its own gate.'
            ) | Add-Content -LiteralPath $env:GITHUB_STEP_SUMMARY -Encoding utf8
        }
        Write-Output "RAG source review: $($record.verdict)"
    }
    Pop-Location
}
exit 0
