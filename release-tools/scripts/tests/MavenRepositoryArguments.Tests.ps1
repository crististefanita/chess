#requires -Version 7.0

[CmdletBinding()]
param([Parameter(Mandatory)][string]$WorkRoot)

$ErrorActionPreference = 'Stop'
. "$PSScriptRoot/../ReleaseWorkspace.ps1"
$workspace = Get-ChessReleaseWorkspace -ScriptDirectory $PSScriptRoot
$external = Assert-ChessExternalDirectory -Path $WorkRoot -ProjectRoot $workspace.ProjectRoot
$scratch = Join-Path $external ('maven-arguments-' + [guid]::NewGuid().ToString('N'))
$cache = Join-Path $scratch 'active cache'
$other = Join-Path $scratch 'download cache'
$builds = Join-Path $scratch 'builds'
New-Item -ItemType Directory -Path $cache, $other, $builds | Out-Null
$script = "$PSScriptRoot/../New-ChessMavenArguments.ps1"

function Confirm([bool]$Condition, [string]$Label) {
    if (!$Condition) { throw $Label }
    "PASS $Label"
}

function Reject([scriptblock]$Action, [string]$Expected) {
    try { & $Action | Out-Null }
    catch {
        Confirm ($_.Exception.Message.Contains($Expected)) $Expected
        return
    }
    throw "Accepted an invalid argument: $Expected"
}

$cold = @(& $script -WorkRoot $builds)
$warm = @(& $script -WorkRoot $builds -CacheRepository $cache, $other)
$first = ($cold[0] -split '=', 2)[1]
$second = ($warm[0] -split '=', 2)[1]
Confirm ($cold.Length -eq 1 -and $cold[0].StartsWith('-Dmaven.repo.local=') -and
    (Test-Path -LiteralPath $first -PathType Container)) 'Cold build allocates one writable repository'
Confirm ($first -ne $second -and (Split-Path $first) -eq $builds -and
    (Split-Path $second) -eq $builds) 'Concurrent builds receive different private repositories'
Confirm ($warm.Length -eq 3 -and $warm[1] -eq "-Dmaven.repo.local.tail=$cache,$other" -and
    $warm[2] -eq '-Dmaven.repo.local.tail.ignoreAvailability=false') 'Ordered cache fallbacks keep Maven availability checks'
Reject { & $script -WorkRoot (Join-Path $cache 'writable') -CacheRepository $cache } 'outside every fallback cache'
Set-Content -LiteralPath (Join-Path $scratch 'cache-file') -Value 'not a directory'
Reject { & $script -WorkRoot $builds -CacheRepository (Join-Path $scratch 'cache-file') } 'existing directory without a comma'
$comma = Join-Path $scratch 'bad,cache'
New-Item -ItemType Directory -Path $comma | Out-Null
Reject { & $script -WorkRoot $builds -CacheRepository $comma } 'existing directory without a comma'
Confirm (@(Get-ChildItem -LiteralPath $cache -Force).Count -eq 0) 'Fallback cache was never used as writable output'
