$ErrorActionPreference = "Continue"

# 1) Get token
$resp = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8081/realms/healthflow-municipal/protocol/openid-connect/token" `
  -ContentType "application/x-www-form-urlencoded" `
  -Body "client_id=healthflow-api&grant_type=password&username=agent1&password=agent1"

$token = $resp.access_token
Write-Host "TOKEN_LENGTH=$($token.Length)"

# 2) Call API (protected)
$body = Get-Content "$env:TEMP\request_payload.json" -Raw

try {
    $result = Invoke-RestMethod -Method Post `
      -Uri "http://localhost:8080/api/requests" `
      -Headers @{ Authorization = "Bearer $token" } `
      -ContentType "application/json" `
      -Body $body

    Write-Host "SUCCESS!"
    Write-Host ($result | ConvertTo-Json -Depth 5)
} catch {
    Write-Host "ERROR! StatusCode: $($_.Exception.Response.StatusCode.value__)"
    Write-Host "Message: $($_.Exception.Message)"
}
