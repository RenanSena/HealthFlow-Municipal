$ErrorActionPreference = "Continue"

# 1) Get token
$resp = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8081/realms/healthflow-municipal/protocol/openid-connect/token" `
  -ContentType "application/x-www-form-urlencoded" `
  -Body "client_id=healthflow-api&grant_type=password&username=agent1&password=agent1"

$token = $resp.access_token
Write-Host "TOKEN obtained (length=$($token.Length))"

# 2) Create 3 requests
Write-Host "`n=== Creating 3 requests ==="

$payloads = @(
    @{citizen=@{fullName='Maria Silva';birthDate='1945-05-10';phone='+351912345678'};requestType='TRANSPORT_URGENT';channel='WEB';description='Transport 1'},
    @{citizen=@{fullName='Joao Santos';birthDate='1980-03-15';phone='+351912345679'};requestType='TRANSPORT_NON_URGENT';channel='PHONE';description='Transport 2'},
    @{citizen=@{fullName='Ana Costa';birthDate='1990-07-20';phone='+351912345680'};requestType='SNS_REFERRAL';channel='EMAIL';description='Referral 1'}
)

foreach ($payload in $payloads) {
    $body = $payload | ConvertTo-Json -Depth 3
    try {
        $result = Invoke-RestMethod -Method Post `
          -Uri "http://localhost:8080/api/requests" `
          -Headers @{ Authorization = "Bearer $token" } `
          -ContentType "application/json" `
          -Body $body
        Write-Host "Created: id=$($result.id), status=$($result.status), priority=$($result.priority)"
    } catch {
        Write-Host "Error creating request: $($_.Exception.Message)"
    }
}

# 3) Test GET with status filter
Write-Host "`n=== GET /api/requests?status=RECEIVED&page=0&size=10 ==="
try {
    $result = Invoke-RestMethod -Method Get `
      -Uri "http://localhost:8080/api/requests?status=RECEIVED&page=0&size=10" `
      -Headers @{ Authorization = "Bearer $token" }
    Write-Host "Total elements: $($result.totalElements)"
    Write-Host "Page size: $($result.size)"
    Write-Host "Content count: $($result.content.Count)"
    foreach ($item in $result.content) {
        Write-Host "  - id=$($item.id), status=$($item.status), priority=$($item.priority), requestType=$($item.requestType)"
    }
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}

# 4) Test GET with priority filter
Write-Host "`n=== GET /api/requests?priority=MEDIUM ==="
try {
    $result = Invoke-RestMethod -Method Get `
      -Uri "http://localhost:8080/api/requests?priority=MEDIUM" `
      -Headers @{ Authorization = "Bearer $token" }
    Write-Host "Total elements: $($result.totalElements)"
    foreach ($item in $result.content) {
        Write-Host "  - id=$($item.id), status=$($item.status), priority=$($item.priority), createdAt=$($item.createdAt)"
    }
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}

# 5) Test GET without filters (should return all, sorted by createdAt desc)
Write-Host "`n=== GET /api/requests (no filters, default sort) ==="
try {
    $result = Invoke-RestMethod -Method Get `
      -Uri "http://localhost:8080/api/requests" `
      -Headers @{ Authorization = "Bearer $token" }
    Write-Host "Total elements: $($result.totalElements)"
    Write-Host "First 3 items (should be newest first):"
    $result.content | Select-Object -First 3 | ForEach-Object {
        Write-Host "  - createdAt=$($_.createdAt), requestType=$($_.requestType)"
    }
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}

Write-Host "`n=== Tests completed ==="
