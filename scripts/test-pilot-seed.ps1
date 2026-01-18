# Test Pilot Seed Script
# This script validates that the pilot demo data was seeded correctly

Write-Host "=== HealthFlow Pilot Seed Validation ===" -ForegroundColor Cyan
Write-Host ""

# Get token
Write-Host "1. Getting authentication token..." -ForegroundColor Yellow
$body = "client_id=healthflow-api&username=manager1&password=manager1&grant_type=password"
try {
    $response = Invoke-RestMethod -Uri "http://localhost:8081/realms/healthflow-municipal/protocol/openid-connect/token" -Method POST -Body $body -ContentType "application/x-www-form-urlencoded"
    $token = $response.access_token
    Write-Host "   Token obtained successfully" -ForegroundColor Green
} catch {
    Write-Host "   Failed to get token: $_" -ForegroundColor Red
    exit 1
}

$headers = @{
    Authorization = "Bearer $token"
    "Content-Type" = "application/json"
}

# Test Dashboard Summary
Write-Host ""
Write-Host "2. Fetching Dashboard Summary..." -ForegroundColor Yellow
try {
    $summary = Invoke-RestMethod -Uri "http://localhost:8080/api/dashboard/summary" -Method GET -Headers $headers
    Write-Host "   Dashboard Summary:" -ForegroundColor Green
    Write-Host "   - Total Open: $($summary.totalOpen)"
    Write-Host "   - Total Breached: $($summary.totalBreached)"
    Write-Host "   - Total Critical: $($summary.totalCritical)"
    Write-Host "   - Avg Completion Hours: $($summary.avgCompletionHours)"
    Write-Host "   - Breach Rate: $($summary.breachRate)%"
} catch {
    Write-Host "   Failed to fetch dashboard summary: $_" -ForegroundColor Red
    exit 1
}

# Test Out of SLA
Write-Host ""
Write-Host "3. Fetching Out of SLA Requests..." -ForegroundColor Yellow
try {
    $outOfSla = Invoke-RestMethod -Uri "http://localhost:8080/api/requests/out-of-sla?page=0&size=5" -Method GET -Headers $headers
    Write-Host "   Out of SLA Requests: $($outOfSla.totalElements) total" -ForegroundColor Green
    foreach ($req in $outOfSla.content) {
        Write-Host "   - $($req.id.Substring(0,8)): $($req.requestType) | $($req.priority) | Due: $($req.dueAt)"
    }
} catch {
    Write-Host "   Failed to fetch out of SLA requests: $_" -ForegroundColor Red
    exit 1
}

# Validation
Write-Host ""
Write-Host "=== Validation Results ===" -ForegroundColor Cyan

$passed = $true

if ($summary.totalOpen -ge 8) {
    Write-Host "[PASS] Total Open >= 8 ($($summary.totalOpen))" -ForegroundColor Green
} else {
    Write-Host "[FAIL] Total Open >= 8 ($($summary.totalOpen))" -ForegroundColor Red
    $passed = $false
}

if ($summary.totalBreached -ge 1) {
    Write-Host "[PASS] Total Breached >= 1 ($($summary.totalBreached))" -ForegroundColor Green
} else {
    Write-Host "[FAIL] Total Breached >= 1 ($($summary.totalBreached))" -ForegroundColor Red
    $passed = $false
}

if ($summary.totalCritical -ge 2) {
    Write-Host "[PASS] Total Critical >= 2 ($($summary.totalCritical))" -ForegroundColor Green
} else {
    Write-Host "[FAIL] Total Critical >= 2 ($($summary.totalCritical))" -ForegroundColor Red
    $passed = $false
}

if ($summary.avgCompletionHours -gt 0) {
    Write-Host "[PASS] Avg Completion Hours > 0 ($($summary.avgCompletionHours))" -ForegroundColor Green
} else {
    Write-Host "[FAIL] Avg Completion Hours > 0 ($($summary.avgCompletionHours))" -ForegroundColor Red
    $passed = $false
}

if ($outOfSla.totalElements -ge 1) {
    Write-Host "[PASS] Out of SLA >= 1 ($($outOfSla.totalElements))" -ForegroundColor Green
} else {
    Write-Host "[FAIL] Out of SLA >= 1 ($($outOfSla.totalElements))" -ForegroundColor Red
    $passed = $false
}

Write-Host ""
if ($passed) {
    Write-Host "=== ALL VALIDATIONS PASSED ===" -ForegroundColor Green
    exit 0
} else {
    Write-Host "=== SOME VALIDATIONS FAILED ===" -ForegroundColor Red
    exit 1
}
