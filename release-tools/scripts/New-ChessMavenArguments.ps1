#requires -Version 7.0

[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$WorkRoot,
    [string[]]$CacheRepository = @()
)

$ErrorActionPreference = 'Stop'
. "$PSScriptRoot/ReleaseWorkspace.ps1"
$workspace = Get-ChessReleaseWorkspace -ScriptDirectory $PSScriptRoot
$root = Assert-ChessExternalDirectory -Path $WorkRoot -ProjectRoot $workspace.ProjectRoot
$caches = foreach ($path in $CacheRepository) {
    $item = Get-Item -LiteralPath $path
    if (!$item.PSIsContainer -or $item.FullName.Contains(',')) {
        throw 'Each Maven cache must be an existing directory without a comma in its path.'
    }
    $relative = [IO.Path]::GetRelativePath($item.FullName, $root)
    if (![IO.Path]::IsPathRooted($relative) -and $relative -ne '..' -and
        !$relative.StartsWith('..' + [IO.Path]::DirectorySeparatorChar, [StringComparison]::Ordinal)) {
        throw 'The writable Maven repository must be outside every fallback cache.'
    }
    $item.FullName
}

$repository = Join-Path $root ('maven-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $repository | Out-Null
"-Dmaven.repo.local=$repository"
if ($caches) {
    "-Dmaven.repo.local.tail=$($caches -join ',')"
    '-Dmaven.repo.local.tail.ignoreAvailability=false'
}
