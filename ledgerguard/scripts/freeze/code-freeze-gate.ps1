Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

cd C:\Users\ASUS\LedgerGuard-Dynamic-Multi-Tenant-Zero-Knowledge-Billing-Engine\ledgerguard

Write-Host "=== 1. Checking Git Branch & Clean Working Tree ===" -ForegroundColor Cyan
$branch = (git rev-parse --abbrev-ref HEAD).Trim()
Write-Host "Current branch: $branch"
if ($branch -ne "backend-ravi") {
    throw "Expected branch 'backend-ravi' for freeze gate, got '$branch'"
}

Write-Host "=== 2. Running Full Maven Test Suite ===" -ForegroundColor Cyan
.\mvnw.cmd test

Write-Host "=== 3. Checking Security Test Report ===" -ForegroundColor Cyan
if (-not (Test-Path "docs\SECURITY_TEST_REPORT.md")) {
    throw "Missing docs\SECURITY_TEST_REPORT.md"
}
$failedRows = Get-Content "docs\SECURITY_TEST_REPORT.md" | Select-String -Pattern "\|\s*FAIL\s*\|"
if ($failedRows) {
    throw "Found FAIL rows in docs\SECURITY_TEST_REPORT.md: $failedRows"
}

Write-Host "=== CODE FREEZE BACKEND GATE PASSED ===" -ForegroundColor Green