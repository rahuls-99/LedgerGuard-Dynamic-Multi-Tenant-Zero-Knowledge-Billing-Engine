Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$projectRoot = "C:\Users\ASUS\LedgerGuard-Dynamic-Multi-Tenant-Zero-Knowledge-Billing-Engine\ledgerguard"
Set-Location $projectRoot

Write-Host "=== 1. Verify Branch ===" -ForegroundColor Cyan
$branch = (git rev-parse --abbrev-ref HEAD).Trim()
if ($branch -ne "backend-ravi") {
    throw "Expected branch 'backend-ravi', found '$branch'"
}

Write-Host "=== 2. Run Security Attack Suite ===" -ForegroundColor Cyan
.\mvnw.cmd test "-Dtest=SignatureAttackIT,TenantAuthAttackIT,EndpointInventoryIT,CanaryAuditIT"

Write-Host "=== 3. Run Full Backend + DB Integration Suite ===" -ForegroundColor Cyan
.\mvnw.cmd test

Write-Host "=== 4. Compile & Package Artifact ===" -ForegroundColor Cyan
.\mvnw.cmd clean test-compile package -DskipTests

Write-Host "=== 5. Verify Git Status ===" -ForegroundColor Cyan
git status
git log -n 3 --oneline