function Get-ChessNativeRunId {
    [CmdletBinding()]
    param([AllowEmptyString()][ValidatePattern('^(?:[a-f0-9]{32})?$')][string]$QualificationRunId)
    if ($QualificationRunId) { return $QualificationRunId }
    return [guid]::NewGuid().ToString('N')
}
