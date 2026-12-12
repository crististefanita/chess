#requires -Version 7.4

[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$SourceCommit,
    [Parameter(Mandatory)][string]$WorkRoot,
    [string[]]$CacheRepository = @()
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
. "$PSScriptRoot/ReleaseWorkspace.ps1"
$workspace = Get-ChessReleaseWorkspace -ScriptDirectory $PSScriptRoot
$checkout = $workspace.ProjectRoot
$work = Assert-ChessExternalDirectory -Path $WorkRoot -ProjectRoot $checkout -MustBeFresh
$null = New-Item -ItemType Directory -Path $work
$source = git -C $checkout rev-parse --verify HEAD
if ($LASTEXITCODE -or $SourceCommit -cnotmatch '^[a-f0-9]{40}$' -or $source -cne $SourceCommit) {
    throw 'Unexpected MatchStore coverage source commit.'
}

Push-Location -LiteralPath $checkout
try {
    $maven = @(./release-tools/scripts/New-ChessMavenArguments.ps1 -WorkRoot $work -CacheRepository $CacheRepository)
    $log = Join-Path $work 'maven.log'
    & mvn @maven -B -ntp -pl atf-tests -am -Pcoverage-audit "-Dchess.extent=$work/extent.html" clean verify *> $log
    if ($LASTEXITCODE) { throw 'MatchStore coverage verification failed. See maven.log.' }

    $coverage = Join-Path $checkout 'atf-tests/target/coverage'
    $class = Join-Path $checkout 'atf-tests/target/classes/ro/atf/chess/match/storage/MatchStore.class'
    foreach ($file in $class, "$coverage/jacoco.exec", "$coverage/report/jacoco.xml",
            "$coverage/report/jacoco.csv", "$coverage/report/index.html", "$work/extent.html") {
        if (!(Test-Path -LiteralPath $file -PathType Leaf) -or (Get-Item -LiteralPath $file).Length -eq 0) {
            throw "Missing or empty coverage evidence: $file"
        }
    }

    $results = @(Get-ChildItem 'atf-tests/target/surefire-reports/TEST-*.xml' -File)
    if (!$results.Count -or !(Select-String -LiteralPath $log -SimpleMatch 'All coverage checks have been met.' -Quiet)) {
        throw 'Coverage must execute the tests and enforce the existing MatchStore floor.'
    }
    $rows = @(Import-Csv -LiteralPath "$coverage/report/jacoco.csv")
    if ($rows.Count -ne 1 -or $rows[0].PACKAGE -cne 'ro.atf.chess.match.storage' -or $rows[0].CLASS -cne 'MatchStore') {
        throw 'Coverage must describe only the outer MatchStore class.'
    }

    $row = $rows[0]
    $receipt = [ordered]@{
        sourceCommit = $source
        profile = 'coverage-audit'
        classSha256 = (Get-FileHash -LiteralPath $class -Algorithm SHA256).Hash.ToLowerInvariant()
        coverageXmlSha256 = (Get-FileHash -LiteralPath "$coverage/report/jacoco.xml" -Algorithm SHA256).Hash.ToLowerInvariant()
        branchCovered = [int]$row.BRANCH_COVERED
        branchMissed = [int]$row.BRANCH_MISSED
        lineCovered = [int]$row.LINE_COVERED
        lineMissed = [int]$row.LINE_MISSED
        surefireReports = $results.Count
    }
    $receipt | ConvertTo-Json | Set-Content -LiteralPath "$work/coverage.json" -Encoding utf8
    $message = "MatchStore coverage verified: $($receipt.branchCovered) branches, $($receipt.lineCovered) lines executed."
    Write-Output $message
    if ($env:GITHUB_STEP_SUMMARY) {
        @('## MatchStore coverage', '', $message, '', "Source commit — $source") |
            Add-Content -LiteralPath $env:GITHUB_STEP_SUMMARY -Encoding utf8
    }
} finally {
    Pop-Location
}
