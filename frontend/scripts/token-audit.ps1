$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$src = Join-Path $root "src"
$tokenFiles = @("index.css", "variables.css", "tokens.css")

$files = Get-ChildItem $src -Recurse -File |
    Where-Object { $_.Extension -in ".css", ".tsx" }

$pattern = '(?i)(#[0-9a-f]{3,8}\b|rgba?\([^)]*\)|\b\d+(?:\.\d+)?px\b|\b\d+(?:\.\d+)?rem\b|box-shadow\s*:\s*[^;]+|z-index\s*:\s*\d+)'

$results = foreach ($file in $files) {
    if ($file.Name -in $tokenFiles) { continue }

    $lineNumber = 0
    foreach ($line in Get-Content $file.FullName) {
        $lineNumber++
        if ($line -match '^\s*(/\*|//|\*|\*\/)') { continue }

        if ($line -match $pattern) {
            [PSCustomObject]@{
                File = $file.FullName.Substring($root.Length + 1)
                Line = $lineNumber
                Value = $line.Trim()
            }
        }
    }
}

Write-Host "`nLedgerGuard UI token audit" -ForegroundColor Cyan

if ($results) {
    $results | Format-Table -AutoSize -Wrap
    Write-Host "Review these matches; not every match is necessarily a defect." -ForegroundColor Yellow
} else {
    Write-Host "No hardcoded values found outside token files." -ForegroundColor Green
}

Write-Host "`nMatches found: $($results.Count)"