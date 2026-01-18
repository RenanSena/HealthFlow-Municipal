$ErrorActionPreference = "Continue"

# 1) Get token
$resp = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8081/realms/healthflow-municipal/protocol/openid-connect/token" `
  -ContentType "application/x-www-form-urlencoded" `
  -Body "client_id=healthflow-api&grant_type=password&username=agent1&password=agent1"

$token = $resp.access_token
Write-Host "TOKEN obtained (length=$($token.Length))"

# 2) Create 5 varied requests
Write-Host "`n=== Creating 5 varied requests ==="
$payloads = @(
    @{citizen=@{fullName='User A';birthDate='1970-01-01';phone='+351111111111'};requestType='TRANSPORT_URGENT';channel='WEB';description='Request A'},
    @{citizen=@{fullName='User B';birthDate='1980-02-02';phone='+351222222222'};requestType='TRANSPORT_NON_URGENT';channel='PHONE';description='Request B'},
    @{citizen=@{fullName='User C';birthDate='1990-03-03';phone='+351333333333'};requestType='SNS_REFERRAL';channel='EMAIL';description='Request C'},
    @{citizen=@{fullName='User D';birthDate='1960-04-04';phone='+351444444444'};requestType='IPSS_SUPPORT';channel='WEB';description='Request D'},
    @{citizen=@{fullName='User E';birthDate='1950-05-05';phone='+351555555555'};requestType='TRANSPORT_URGENT';channel='PHONE';description='Request E'}
)

$createdIds = @()
foreach ($payload in $payloads) {
    $body = $payload | ConvertTo-Json -Depth 3
    try {
        $result = Invoke-RestMethod -Method Post `
          -Uri "http://localhost:8080/api/requests" `
          -Headers @{ Authorization = "Bearer $token" } `
          -ContentType "application/json" `
          -Body $body
        Write-Host "Created: id=$($result.id), type=$($result.requestType), priority=$($result.priority)"
        $createdIds += $result.id
    } catch {
        Write-Host "Error creating request: $($_.Exception.Message)"
    }
}

# 3) Complete 2 requests using PATCH
Write-Host "`n=== Completing 2 requests ==="
for ($i = 0; $i -lt 2 -and $i -lt $createdIds.Count; $i++) {
    $id = $createdIds[$i]
    try {
        $result = Invoke-RestMethod -Method Patch `
          -Uri "http://localhost:8080/api/requests/$id/complete" `
          -Headers @{ Authorization = "Bearer $token" }
        Write-Host "Completed: id=$($result.id), status=$($result.status), completedAt=$($result.completedAt)"
    } catch {
        Write-Host "Error completing request $id : $($_.Exception.Message)"
    }
}

# 4) Call dashboard endpoints
Write-Host "`n=== GET /api/dashboard/summary ==="
try {
    $result = Invoke-RestMethod -Method Get `
      -Uri "http://localhost:8080/api/dashboard/summary" `
      -Headers @{ Authorization = "Bearer $token" }
    Write-Host ($result | ConvertTo-Json)
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}

Write-Host "`n=== GET /api/dashboard/by-status ==="
try {
    $result = Invoke-RestMethod -Method Get `
      -Uri "http://localhost:8080/api/dashboard/by-status" `
      -Headers @{ Authorization = "Bearer $token" }
    Write-Host ($result | ConvertTo-Json)
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}

Write-Host "`n=== GET /api/dashboard/by-type ==="
try {
    $result = Invoke-RestMethod -Method Get `
      -Uri "http://localhost:8080/api/dashboard/by-type" `
      -Headers @{ Authorization = "Bearer $token" }
    Write-Host ($result | ConvertTo-Json)
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}

Write-Host "`n=== GET /api/dashboard/by-priority ==="
try {
    $result = Invoke-RestMethod -Method Get `
      -Uri "http://localhost:8080/api/dashboard/by-priority" `
      -Headers @{ Authorization = "Bearer $token" }
    Write-Host ($result | ConvertTo-Json)
} catch {
    Write-Host "Error: $($_.Exception.Message)"
}

Write-Host "`n=== Dashboard Tests completed ==="
