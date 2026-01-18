$ErrorActionPreference = "Continue"

# 1) Get token for manager1 (CASE_MANAGER)
Write-Host "=== Getting token for manager1 (CASE_MANAGER) ==="
$resp = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8081/realms/healthflow-municipal/protocol/openid-connect/token" `
  -ContentType "application/x-www-form-urlencoded" `
  -Body "client_id=healthflow-api&grant_type=password&username=manager1&password=manager1"

$managerToken = $resp.access_token
Write-Host "Manager TOKEN obtained (length=$($managerToken.Length))"

# 2) Export dashboard.csv
Write-Host "`n=== Exporting dashboard.csv ==="
try {
    Invoke-WebRequest -Method Get `
      -Uri "http://localhost:8080/api/export/dashboard.csv" `
      -Headers @{ Authorization = "Bearer $managerToken" } `
      -OutFile "dashboard.csv"
    Write-Host "dashboard.csv saved successfully"
    Write-Host "`nFirst 15 lines of dashboard.csv:"
    Get-Content "dashboard.csv" -TotalCount 15
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}

# 3) Export out-of-sla.csv
Write-Host "`n=== Exporting out-of-sla.csv ==="
try {
    Invoke-WebRequest -Method Get `
      -Uri "http://localhost:8080/api/export/out-of-sla.csv" `
      -Headers @{ Authorization = "Bearer $managerToken" } `
      -OutFile "out-of-sla.csv"
    Write-Host "out-of-sla.csv saved successfully"
    Write-Host "`nFirst 15 lines of out-of-sla.csv:"
    Get-Content "out-of-sla.csv" -TotalCount 15
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}

# 4) Test with agent1 (CASE_AGENT) - should be 403
Write-Host "`n=== Testing with agent1 (CASE_AGENT) - should be 403 ==="
$resp2 = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8081/realms/healthflow-municipal/protocol/openid-connect/token" `
  -ContentType "application/x-www-form-urlencoded" `
  -Body "client_id=healthflow-api&grant_type=password&username=agent1&password=agent1"

$agentToken = $resp2.access_token

try {
    $result = Invoke-WebRequest -Method Get `
      -Uri "http://localhost:8080/api/export/dashboard.csv" `
      -Headers @{ Authorization = "Bearer $agentToken" } `
      -ErrorAction Stop
    Write-Host "Status: $($result.StatusCode) (unexpected - should be 403)"
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    Write-Host "Status: $statusCode (expected 403)"
}

Write-Host "`n=== Export Tests completed ==="
