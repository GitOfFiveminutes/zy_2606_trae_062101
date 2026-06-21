# API Test Script for Community Parking Assist System

$baseUrl = "http://localhost:8080"

function Test-Endpoint {
    param($name, $url, $method = "GET", $body = $null, $headers = @{})

    Write-Host "=== Test: $name ===" -ForegroundColor Cyan
    Write-Host "URL: $method $url"

    try {
        if ($body) {
            $jsonBody = $body | ConvertTo-Json -Depth 10
            $result = Invoke-RestMethod -Uri $url -Method $method -Body $jsonBody -ContentType "application/json" -Headers $headers
        } else {
            $result = Invoke-RestMethod -Uri $url -Method $method -Headers $headers
        }

        Write-Host "Result: code=$($result.code), message=$($result.message)"
        if ($result.data) {
            $dataStr = $result.data | ConvertTo-Json -Depth 5
            Write-Host "Data: $dataStr"
        }
        Write-Host ""
        return $result
    } catch {
        Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
        if ($_.Exception.Response) {
            $stream = $_.Exception.Response.GetResponseStream()
            $reader = New-Object System.IO.StreamReader($stream)
            $errorBody = $reader.ReadToEnd()
            Write-Host "Response: $errorBody" -ForegroundColor Red
        }
        Write-Host ""
        return $null
    }
}

Write-Host "`n===== Community Parking Assist API Test =====`n" -ForegroundColor Yellow

# 1. Register user
Test-Endpoint -name "Register User" -url "$baseUrl/api/user/register" -method POST -body @{
    phone = "13800138001"
    password = "123456"
    nickname = "TestUser"
}

# 2. Login
$loginResult = Test-Endpoint -name "User Login" -url "$baseUrl/api/user/login" -method POST -body @{
    phone = "13800138001"
    password = "123456"
}

if ($loginResult -and $loginResult.data.token) {
    $token = $loginResult.data.token
    $authHeaders = @{ "Authorization" = "Bearer $token" }
    Write-Host "Token obtained successfully`n" -ForegroundColor Green
} else {
    Write-Host "Login failed, aborting test" -ForegroundColor Red
    exit 1
}

# 3. Add vehicle
$vehicleResult = Test-Endpoint -name "Add Vehicle" -url "$baseUrl/api/vehicle" -method POST -headers $authHeaders -body @{
    plateNumber = "京A12345"
    carType = "VW Lavida"
    color = "White"
}

# 4. Get vehicle list
Test-Endpoint -name "Get Vehicle List" -url "$baseUrl/api/vehicle" -headers $authHeaders

# 5. Register parking
$parkingResult = Test-Endpoint -name "Register Parking" -url "$baseUrl/api/parking/register" -method POST -headers $authHeaders -body @{
    vehicleId = 1
    expectedDuration = 60
    contactPhone = "13800138001"
    parkingLocation = "Building 3 front"
}

# 6. Get my parking records
Test-Endpoint -name "My Parking Records" -url "$baseUrl/api/parking/my" -headers $authHeaders

# 7. Scan parking code (public API)
if ($parkingResult -and $parkingResult.data.parkingCode) {
    $parkingCode = $parkingResult.data.parkingCode
    Test-Endpoint -name "Scan Parking Code" -url "$baseUrl/api/parking/scan/$parkingCode"
}

# 8. Create move car request (anonymous)
Test-Endpoint -name "Create Move Request" -url "$baseUrl/api/move/request" -method POST -body @{
    parkingCode = $parkingCode
    requestLocation = "Building 3 back"
    requesterPhone = "13900139001"
}

# 9. Get received move requests
Test-Endpoint -name "Received Move Requests" -url "$baseUrl/api/move/received" -headers $authHeaders

# 10. Respond to move request
Test-Endpoint -name "Respond Move Request" -url "$baseUrl/api/move/respond/1" -method POST -headers $authHeaders -body @{
    responseStatus = "DEPARTED"
    responseRemark = "Be right there"
}

# 11. Get received requests again (to verify status update)
Test-Endpoint -name "Received Requests (Verified)" -url "$baseUrl/api/move/received" -headers $authHeaders

Write-Host "`n===== Test Complete =====" -ForegroundColor Yellow
