$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$src = Join-Path $root "src"
$tokenFiles = @("index.css", "variables.css", "tokens.css")

$cssPattern = '^\s*(?<property>color|background(?:-color)?|border(?:-color)?|border-radius|padding(?:-[\w-]+)?|margin(?:-[\w-]+)?|gap|row-gap|column-gap|font-size|box-shadow|z-index)\s*:\s*(?<value>[^;]+);'

$tsxPattern = '(?<property>color|backgroundColor|borderColor|borderRadius|padding|paddingTop|paddingBottom|paddingLeft|paddingRight|margin|marginTop|marginBottom|marginLeft|marginRight|gap|rowGap|columnGap|fontSize|boxShadow|zIndex)\s*:\s*(?<value>#[0-9a-fA-F]{3,8}|rgba?\([^)]*\)|\d+(?:\.\d+)?(?:px|rem)?|["''][^"'']+["''])'

$results = @()

$files = Get-ChildItem $src -Recurse -File |
    Where-Object { $_.Extension -in ".css", ".tsx" }

foreach ($file in $files) {
    if ($file.Name -in $tokenFiles) { continue }

    $lineNumber = 0

    foreach ($line in Get-Content $file.FullName) {
        $lineNumber++

        if ($line -match '^\s*(/\*|//|\*)') { continue }

        $matchesToCheck = @()

        if ($file.Extension -eq ".css") {
            $match = [regex]::Match($line, $cssPattern)
            if ($match.Success) {
                $matchesToCheck += @{
                    Property = $match.Groups["property"].Value
                    Value = $match.Groups["value"].Value.Trim()
                }
            }
        }
        elseif ($line -match 'style\s*=|style\s*:\s*\{\{') {
            foreach ($match in [regex]::Matches($line, $tsxPattern)) {
                $matchesToCheck += @{
                    Property = $match.Groups["property"].Value
                    Value = $match.Groups["value"].Value.Trim()
                }
            }
        }

        foreach ($item in $matchesToCheck) {
            $property = $item.Property
            $value = $item.Value
            $isHardcoded = $false

            if ($property -match 'color|background|borderColor') {
                $isHardcoded = $value -match '#[0-9a-fA-F]{3,8}|rgba?\('
            }
            elseif ($property -eq "box-shadow" -or $property -eq "boxShadow") {
                $isHardcoded = $value -match '#[0-9a-fA-F]{3,8}|rgba?\(|\d+px'
            }
            elseif ($property -eq "z-index" -or $property -eq "zIndex") {
                $isHardcoded = $value -match '^\d+$'
            }
            else {
                $isHardcoded = $value -match '\d+(?:\.\d+)?(px|rem)\b|^\d+(?:\.\d+)?$'
            }

            if ($isHardcoded) {
                $results += [PSCustomObject]@{
                    File = $file.FullName.Substring($root.Length + 1)
                    Line = $lineNumber
                    Property = $property
                    Value = $value
                }
            }
        }
    }
}

Write-Host "`nLedgerGuard UI token audit" -ForegroundColor Cyan

if ($results.Count -gt 0) {
    $results | Format-Table -AutoSize -Wrap
    Write-Host "Review each result; matches are candidates, not automatic defects." -ForegroundColor Yellow
}
else {
    Write-Host "No candidate hardcoded values found by this scan." -ForegroundColor Green
}

Write-Host "`nCandidate matches: $($results.Count)"
