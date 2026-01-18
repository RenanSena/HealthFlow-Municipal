$ErrorActionPreference = "Continue"

# 1) Get token
$resp = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8081/realms/healthflow-municipal/protocol/openid-connect/token" `
  -ContentType "application/x-www-form-urlencoded" `
  -Body "client_id=healthflow-api&grant_type=password&username=agent1&password=agent1"

$token = $resp.access_token
Write-Host "TOKEN obtained (length=$($token.Length))"

# 2) Create a TRANSPORT_URGENT request
Write-Host "`n=== Creating TRANSPORT_URGENT request ==="
$payload = @{
    citizen = @{
        fullName = 'Test SLA User'
        birthDate = '1960-01-15'
        phone = '+351999888777'
    }
    requestType = 'TRANSPORT_URGENT'
    channel = 'WEB'
    description = 'Test SLA tracking'
} | ConvertTo-Json -Depth 3

try {
    $result = Invoke-RestMethod -Method Post `
      -Uri "http://localhost:8080/api/requests" `
      -Headers @{ Authorization = "Bearer $token" } `
      -ContentType "application/json" `
      -Body $payload
    
    Write-Host "Created request:"
    Write-Host "  id: $($result.id)"
    Write-Host "  status: $($result.status)"
    Write-Host "  priority: $($result.priority)"
    Write-Host "  requestType: $($result.requestType)"
    Write-Host "  createdAt: $($result.createdAt)"
    Write-Host "  dueAt: $($result.dueAt)"
    Write-Host "  slaBreached: $($result.slaBreached)"
    
    $requestId = $result.id
} catch {
    Write-Host "Error creating request: $($_.Exception.Message)"
    exit 1
}

# 3) Test GET /api/requests to verify dueAt and slaBreached are included
Write-Host "`n=== GET /api/requests (verify dueAt and slaBreached) ==="
try {
    $result = Invoke-RestMethod -Method Get `
      -Uri "http://localhost:8080/api/requests?size=3" `
      -Headers @{ Authorization = "Bearer $token" }
    Write-Host "Total elements: $($result.totalElements)"
    foreach ($item in $result.content | Select-Object -First 3) {
        Write-Host "  - id=$($item.id), dueAt=$($item.dueAt), slaBreached=$($item.slaBreached)"
    }
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}

# 4) Test GET /api/requests/out-of-sla
Write-Host "`n=== GET /api/requests/out-of-sla ==="
try {
    $result = Invoke-RestMethod -Method Get `
      -Uri "http://localhost:8080/api/requests/out-of-sla" `
      -Headers @{ Authorization = "Bearer $token" }
    Write-Host "Total out-of-sla: $($result.totalElements)"
    foreach ($item in $result.content) {
        Write-Host "  - id=$($item.id), dueAt=$($item.dueAt), slaBreached=$($item.slaBreached)"
    }
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}

# 5) Test GET /api/requests/critical
Write-Host "`n=== GET /api/requests/critical ==="
try {
    $result = Invoke-RestMethod -Method Get `
      -Uri "http://localhost:8080/api/requests/critical" `
      -Headers @{ Authorization = "Bearer $token" }
    Write-Host "Total critical: $($result.totalElements)"
    foreach ($item in $result.content | Select-Object -First 5) {
        Write-Host "  - id=$($item.id), priority=$($item.priority), slaBreached=$($item.slaBreached)"
    }
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}

Write-Host "`n=== SLA Tests completed ==="
