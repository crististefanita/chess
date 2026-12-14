#requires -Version 7.0

function Get-ChessReleaseWorkspace {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$ScriptDirectory)
    $directory = Get-Item -LiteralPath ([IO.Path]::GetFullPath($ScriptDirectory))
    if (!$directory.PSIsContainer) { $directory = $directory.Directory }
    for ($candidate = $directory; $null -ne $candidate; $candidate = $candidate.Parent) {
        $root = $candidate.FullName
        if ((Test-Path -LiteralPath (Join-Path $root 'pom.xml') -PathType Leaf) -and
            (Test-Path -LiteralPath (Join-Path $root 'release-tools/pom.xml') -PathType Leaf) -and
            (Test-Path -LiteralPath (Join-Path $root 'chess-core') -PathType Container) -and
            (Test-Path -LiteralPath (Join-Path $root 'artifacts/releases/index.json') -PathType Leaf)) {
            return [pscustomobject]@{
                ProjectRoot = $root
                ModuleRoot = Join-Path $root 'release-tools'
                Scripts = Join-Path $root 'release-tools/scripts'
                Signing = Join-Path $root 'release-tools/.atf-signing'
            }
        }
    }
    throw "No Chess release workspace above $ScriptDirectory"
}

function Assert-ChessExternalDirectory {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$Path, [Parameter(Mandatory)][string]$ProjectRoot, [switch]$MustBeFresh)
    $full = [IO.Path]::GetFullPath($Path)
    $root = [IO.Path]::GetFullPath($ProjectRoot).TrimEnd('\', '/')
    $systemTemp = Join-Path ([Environment]::GetFolderPath('LocalApplicationData')) 'Temp'
    foreach ($excluded in @($root, $systemTemp)) {
        $prefix = $excluded.TrimEnd('\', '/')
        if ($full.Equals($prefix, [StringComparison]::OrdinalIgnoreCase) -or
            $full.StartsWith($prefix + [IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase)) {
            throw 'Release output must stay outside the checkout and Windows Temp.'
        }
    }
    if ($MustBeFresh -and (Test-Path -LiteralPath $full)) { throw 'Use a fresh external output directory.' }
    return $full
}

function Get-ChessReleaseClasspath {
    [CmdletBinding()]
    param([Parameter(Mandatory)][string]$ModuleRoot)
    $classes = Join-Path $ModuleRoot 'target/classes'
    $yaml = Join-Path $ModuleRoot 'target/lib/snakeyaml-2.2.jar'
    if (!(Test-Path -LiteralPath (Join-Path $classes 'ro/atf/chess/release/ReleaseGate.class') -PathType Leaf) -or
        !(Test-Path -LiteralPath $yaml -PathType Leaf)) {
        throw 'Build the release-tools module before invoking its Java commands.'
    }
    $project = Split-Path -Parent ([IO.Path]::GetFullPath($ModuleRoot))
    $manifestPath = Join-Path $project 'lib/library-provenance.json'
    if (!(Test-Path -LiteralPath $manifestPath -PathType Leaf)) { throw 'Missing runtime publication policy; restore lib/library-provenance.json.' }
    $manifest = Get-Content -LiteralPath $manifestPath -Raw | ConvertFrom-Json
    $role = $manifest.governanceKit
    if (!$role -or $role.coordinate -notmatch '^atf\.api:atf-governance-kit:[^:\s]+$' -or @($role.dependencies).Count -eq 0) {
        throw 'Declare the selected Governance Kit and its neutral Core runtime dependency.'
    }
    $coordinates = @($role.coordinate) + @($role.dependencies | ForEach-Object coordinate)
    if (@($coordinates | Select-Object -Unique).Count -ne $coordinates.Count) { throw 'Runtime publication roles must be distinct.' }
    $runtime = Join-Path $ModuleRoot 'target/lib'
    $selected = [Collections.Generic.List[string]]::new()
    foreach ($coordinate in $coordinates) {
        $entries = @($manifest.files | Where-Object coordinate -CEQ $coordinate)
        if ($entries.Count -ne 1 -or $entries[0].file -cne [IO.Path]::GetFileName($entries[0].file)) {
            throw ('One canonical runtime binary pin is required for ' + $coordinate)
        }
        $entry = $entries[0]
        $binary = Join-Path $runtime $entry.file
        if (!(Test-Path -LiteralPath $binary -PathType Leaf) -or $entry.sha256 -cnotmatch '^[a-f0-9]{64}$' -or
                (Get-FileHash -LiteralPath $binary -Algorithm SHA256).Hash.ToLowerInvariant() -cne $entry.sha256) {
            throw ('Selected runtime binary is missing or changed: ' + $entry.file + '. Rebuild the independent release-tools module.')
        }
        $selected.Add($binary)
    }
    $sidecars = @(Get-ChildItem -LiteralPath $runtime -Filter '*.jar' -File | Sort-Object Name)
    if (@($sidecars | Where-Object { $_.Name -like 'atf-*.jar' -and $_.FullName -cnotin $selected }).Count) {
        throw 'Stale ATF runtime sidecars remain; rebuild the isolated release-tools output.'
    }
    $vendor = @($sidecars | Where-Object { $_.Name -notlike 'atf-*.jar' -and $_.FullName -cne $yaml } | ForEach-Object FullName)
    return (@($classes, $yaml) + @($selected) + $vendor) -join [IO.Path]::PathSeparator
}
