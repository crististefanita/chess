#requires -Version 7.4
[CmdletBinding()]
param([Parameter(Mandatory)][string]$WorkRoot)

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$build = $env:CHESS_BUILD_RECEIPT | ConvertFrom-Json
$source = $build.sourceCommit
$run = $env:CHESS_QUALIFICATION_RUN
$base = $env:CHESS_REVIEW_BASE
$mode = $env:CHESS_EVIDENCE
if ($source -cnotmatch '^[a-f0-9]{40}$' -or $base -cnotmatch '^[a-f0-9]{40}$' -or
    $run -cnotmatch '^[a-f0-9]{32}$' -or $build.apkSha256 -cnotmatch '^[a-f0-9]{64}$' -or
    $mode -cnotin @('components', 'rag')) {
    throw 'Invalid APK proof identity.'
}

function Assert-Exit([int]$ExitCode, [string]$Step) {
    if ($ExitCode) { throw "$Step failed with exit code $ExitCode." }
}

git merge-base --is-ancestor $source $env:GITHUB_SHA
Assert-Exit $LASTEXITCODE 'Producer ancestry'
$checkout = (Resolve-Path -LiteralPath 'producer').Path
$proof = Join-Path $WorkRoot 'evidence'
$receipts = Join-Path $proof 'surefire'
$probe = Join-Path $WorkRoot 'jvm-probes'
$null = New-Item -ItemType Directory -Path $receipts, $probe
$candidate = Join-Path $proof 'build-artifact.json'
$env:CHESS_BUILD_RECEIPT | Set-Content -LiteralPath $candidate -Encoding utf8NoBOM

Push-Location -LiteralPath $checkout
try {
    if ((git rev-parse HEAD).Trim() -cne $source -or @(git status --porcelain).Count) {
        throw 'APK proof requires the clean producer checkout.'
    }
    git merge-base --is-ancestor $base $source
    Assert-Exit $LASTEXITCODE 'Review-base ancestry'

    $cache = Join-Path ([Environment]::GetFolderPath('UserProfile')) '.m2/repository'
    $repository = @{WorkRoot = $WorkRoot}
    if (Test-Path -LiteralPath $cache -PathType Container) { $repository.CacheRepository = $cache }
    $maven = @(./release-tools/scripts/New-ChessMavenArguments.ps1 @repository)
    $common = @('-B', '-ntp', '-pl', 'atf-tests', '-am', 'test', '-Dsurefire.failIfNoSpecifiedTests=false',
        "-DargLine=-Djava.io.tmpdir=$probe")

    if ($mode -ceq 'components') {
        $site = @(./web/tools/Build-ChessWeb.ps1 -WorkRoot (Join-Path $WorkRoot 'web'))[-1]
        if (!(Test-Path -LiteralPath $site -PathType Container)) { throw 'The Web build did not return a bundle.' }
        $archive = Join-Path $WorkRoot 'stockfish-windows-x86-64-universal.zip'
        Invoke-WebRequest 'https://github.com/official-stockfish/Stockfish/releases/download/sf_19/stockfish-windows-x86-64-universal.zip' -OutFile $archive
        if ((Get-FileHash -LiteralPath $archive).Hash.ToLowerInvariant() -cne '3c8bf1f9ea66a09350a40df4f632288285ac206d99f33ab5842c408fc30b48a7') {
            throw 'Stockfish archive fingerprint does not match.'
        }
        $stockfish = Join-Path $WorkRoot 'stockfish'
        Expand-Archive -LiteralPath $archive -DestinationPath $stockfish
        $exe = @(Get-ChildItem -LiteralPath $stockfish -Recurse -Filter 'stockfish-windows-x86-64-universal.exe' -File)
        if ($exe.Count -ne 1) { throw 'Expected one pinned Stockfish executable.' }
        $env:J7_STOCKFISH_BUNDLE = "$site"
        $argsForSuite = @('-Dtest=ChessComponentSuite', "-Dchess.extent=$proof/components.html",
            "-Dchess.qualification.commit=$source", "-Dchess.qualification.runId=$run",
            "-Dchess.study.bundle=$site", "-Dchess.web.bundle=$site", "-Dchess.stockfish.bundle=$site",
            "-Dchess.stockfish.executable=$($exe[0].FullName)", "-Dchess.stockfish.receipts=$proof/stockfish")
        & mvn @maven @common @argsForSuite
        Assert-Exit $LASTEXITCODE 'JVM component suite'
        Copy-Item -Path 'atf-tests/target/surefire-reports/TEST-*.xml' -Destination $receipts
        [ordered]@{sourceCommit=$source;qualificationRunId=$run;selector='ChessComponentSuite';mavenExitCode=0} |
            ConvertTo-Json | Set-Content -LiteralPath "$proof/execution.json" -Encoding utf8NoBOM
        return
    }

    & mvn @maven -B -ntp -pl release-tools -am compile
    Assert-Exit $LASTEXITCODE 'Release tools build'
    . ./release-tools/scripts/ReleaseWorkspace.ps1
    $classpath = Get-ChessReleaseClasspath -ModuleRoot (Resolve-Path ./release-tools)
    $plan = Join-Path $proof 'plan.yaml'
    $selection = @(& java -cp $classpath ro.atf.chess.release.rag.ReleaseRag --plan . $candidate $base $run $plan)
    Assert-Exit $LASTEXITCODE 'APK RAG plan'
    $selection | Set-Content -LiteralPath "$proof/guidance.txt" -Encoding utf8NoBOM
    $selector = @($selection -like 'JVM_SELECTOR | *')
    if ($selector.Count -ne 1) { throw 'Expected exactly one RAG JVM selector.' }
    $selector = $selector[0].Substring('JVM_SELECTOR | '.Length)
    $planHash = (Get-FileHash -LiteralPath $plan).Hash.ToLowerInvariant()

    $runtime = Join-Path $WorkRoot 'langgraph'
    $null = New-Item -ItemType Directory -Path $runtime
    foreach ($file in 'package.json', 'package-lock.json', 'pilot.mjs') {
        Copy-Item -LiteralPath "release-tools/langgraph/$file" -Destination $runtime
    }
    & npm --prefix $runtime ci --ignore-scripts --no-audit --no-fund > "$proof/langgraph-install.log"
    Assert-Exit $LASTEXITCODE 'LangGraph lock install'
    $pilot = Join-Path $runtime 'pilot.mjs'
    node $pilot start $classpath . $candidate $base $run $plan $receipts "$proof/start.json" > "$proof/start.log"
    if ($LASTEXITCODE -ne 0 -and $LASTEXITCODE -ne 2) { Assert-Exit $LASTEXITCODE 'RAG checkpoint' }
    $ragArgs = @("-Dtest=$selector", '-DexcludedGroups=external-receipt', "-Dchess.extent=$proof/rag-components.html",
        "-Dchess.preflight.commit=$source", "-Dchess.preflight.runId=$run", "-Dchess.rag.planSha256=$planHash")
    & mvn @maven @common @ragArgs
    Assert-Exit $LASTEXITCODE 'Selected RAG checks'
    foreach ($test in $selector.Split(',')) {
        Copy-Item -LiteralPath "atf-tests/target/surefire-reports/TEST-$test.xml" -Destination $receipts
    }
    java -cp $classpath ro.atf.chess.release.rag.ReleaseRag --index . $candidate $plan "$receipts/index.yaml" > "$proof/index.log"
    Assert-Exit $LASTEXITCODE 'RAG evidence index'
    java -cp $classpath ro.atf.chess.release.rag.ReleaseRag --evidence . $candidate $plan "$receipts/index.yaml" > "$proof/review.txt"
    Assert-Exit $LASTEXITCODE 'RAG evidence verification'
    node $pilot resume $classpath . $candidate $base $run $plan $receipts "$proof/final.json" "$proof/start.json" > "$proof/final.log"
    $state = Get-Content -Raw -LiteralPath "$proof/final.json" | ConvertFrom-Json
    if ($state.status -cnotin @('RECEIPTS_MATCHED','NEEDS_REVIEW') -or
        @($state.evidence.PSObject.Properties | Where-Object { $_.Value.status -cnotin @('OBSERVED','REVALIDATED') }).Count) {
        throw 'Some selected RAG receipts were not verified.'
    }
    Write-Output "APK RAG proof: $($state.status)"
    exit 0
} finally {
    Pop-Location
}
