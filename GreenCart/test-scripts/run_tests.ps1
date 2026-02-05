# GreenCart GPS Tracking System - Automated Test Suite
# PowerShell Test Script

Write-Host "==================================" -ForegroundColor Green
Write-Host "GreenCart GPS Tracking Test Suite" -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Green
Write-Host ""

# Configuration
$BaseUrl = "http://localhost:8080"
$JobId = 1
$TestDuration = 30 # seconds
$UpdateInterval = 5 # seconds

# Test Results
$TestResults = @()

function Log-Test {
    param(
        [string]$TestName,
        [bool]$Passed,
        [string]$Details
    )
    
    $Status = if ($Passed) { "✅ PASS" } else { "❌ FAIL" }
    $Color = if ($Passed) { "Green" } else { "Red" }
    
    Write-Host "$Status - $TestName" -ForegroundColor $Color
    if ($Details) {
        Write-Host "   $Details" -ForegroundColor Gray
    }
    
    $TestResults += [PSCustomObject]@{
        Test = $TestName
        Status = $Status
        Details = $Details
        Timestamp = Get-Date -Format "HH:mm:ss"
    }
}

# Test 1: Server Health Check
Write-Host "`n[Test 1] Server Health Check" -ForegroundColor Cyan
Write-Host "-----------------------------" -ForegroundColor Cyan

try {
    $response = Invoke-WebRequest -Uri "$BaseUrl/" -Method Get -UseBasicParsing -TimeoutSec 10
    if ($response.StatusCode -eq 200) {
        Log-Test "Server Running" $true "Status: $($response.StatusCode)"
    } else {
        Log-Test "Server Running" $false "Unexpected status: $($response.StatusCode)"
    }
} catch {
    Log-Test "Server Running" $false $_.Exception.Message
    Write-Host "`n❌ Server is not running. Please start the application first." -ForegroundColor Red
    exit 1
}

# Test 2: API Endpoints
Write-Host "`n[Test 2] API Endpoints Check" -ForegroundColor Cyan
Write-Host "-----------------------------" -ForegroundColor Cyan

$endpoints = @(
    @{ Name = "Login Page"; Url = "/login"; Method = "GET" },
    @{ Name = "Location API"; Url = "/api/v1/location/job/1"; Method = "GET" }
)

foreach ($endpoint in $endpoints) {
    try {
        $response = Invoke-WebRequest -Uri "$BaseUrl$($endpoint.Url)" -Method $endpoint.Method -UseBasicParsing -TimeoutSec 10
        if ($response.StatusCode -eq 200) {
            Log-Test $endpoint.Name $true "Status: $($response.StatusCode)"
        } else {
            Log-Test $endpoint.Name $false "Status: $($response.StatusCode)"
        }
    } catch {
        Log-Test $endpoint.Name $false "Error: $($_.Exception.Message)"
    }
}

# Test 3: GPS Location Updates
Write-Host "`n[Test 3] GPS Location Update API" -ForegroundColor Cyan
Write-Host "---------------------------------" -ForegroundColor Cyan

# Simulated GPS route (New York area)
$route = @(
    @{ Lat = 40.7128; Lon = -74.0060 },  # Times Square
    @{ Lat = 40.7489; Lon = -73.9680 },  # Midtown
    @{ Lat = 40.7829; Lon = -73.9654 },  # Central Park
    @{ Lat = 40.8008; Lon = -73.9658 },  # Upper West Side
    @{ Lat = 40.8298; Lon = -73.9256 }   # Bronx
)

$successCount = 0
$failCount = 0

foreach ($point in $route) {
    $body = @{
        jobId = $JobId
        latitude = $point.Lat
        longitude = $point.Lon
    } | ConvertTo-Json

    try {
        $response = Invoke-RestMethod -Uri "$BaseUrl/api/v1/location/update" `
            -Method Post `
            -Body $body `
            -ContentType "application/json" `
            -TimeoutSec 10

        if ($response.success) {
            $successCount++
            Write-Host "   ✓ Sent GPS point: ($($point.Lat), $($point.Lon))" -ForegroundColor Green
        } else {
            $failCount++
            Write-Host "   ✗ Failed: $($response.message)" -ForegroundColor Red
        }
    } catch {
        $failCount++
        Write-Host "   ✗ Error: $($_.Exception.Message)" -ForegroundColor Red
    }

    Start-Sleep -Milliseconds 500
}

$allPassed = ($failCount -eq 0)
Log-Test "GPS Location Updates" $allPassed "Success: $successCount, Failed: $failCount"

# Test 4: Location History Query
Write-Host "`n[Test 4] Location History Query" -ForegroundColor Cyan
Write-Host "--------------------------------" -ForegroundColor Cyan

try {
    $response = Invoke-RestMethod -Uri "$BaseUrl/api/v1/location/job/$JobId" -Method Get -TimeoutSec 10
    
    if ($response.success) {
        Log-Test "Query Location History" $true "Total points: $($response.totalPoints)"
        Write-Host "   Job ID: $($response.jobId)" -ForegroundColor Gray
        Write-Host "   GPS Points: $($response.totalPoints)" -ForegroundColor Gray
        
        if ($response.totalPoints -gt 0) {
            $first = $response.locations[0]
            $last = $response.locations[-1]
            Write-Host "   First: ($($first.latitude), $($first.longitude))" -ForegroundColor Gray
            Write-Host "   Last: ($($last.latitude), $($last.longitude))" -ForegroundColor Gray
        }
    } else {
        Log-Test "Query Location History" $false $response.message
    }
} catch {
    Log-Test "Query Location History" $false $_.Exception.Message
}

# Test 5: Distance Calculation
Write-Host "`n[Test 5] Distance Calculation (Haversine)" -ForegroundColor Cyan
Write-Host "-------------------------------------------" -ForegroundColor Cyan

function Calculate-HaversineDistance {
    param(
        [double]$lat1,
        [double]$lon1,
        [double]$lat2,
        [double]$lon2
    )
    
    $R = 6371 # Earth radius in km
    $dLat = [Math]::PI * ($lat2 - $lat1) / 180
    $dLon = [Math]::PI * ($lon2 - $lon1) / 180
    
    $lat1Rad = [Math]::PI * $lat1 / 180
    $lat2Rad = [Math]::PI * $lat2 / 180
    
    $a = [Math]::Sin($dLat/2) * [Math]::Sin($dLat/2) + 
         [Math]::Cos($lat1Rad) * [Math]::Cos($lat2Rad) * 
         [Math]::Sin($dLon/2) * [Math]::Sin($dLon/2)
    
    $c = 2 * [Math]::Atan2([Math]::Sqrt($a), [Math]::Sqrt(1-$a))
    
    return $R * $c
}

# Test known distances
$testCases = @(
    @{ 
        Name = "NY to Boston"
        Lat1 = 40.7128; Lon1 = -74.0060
        Lat2 = 42.3601; Lon2 = -71.0589
        Expected = 306
    },
    @{
        Name = "Times Square to Central Park"
        Lat1 = 40.7580; Lon1 = -73.9855
        Lat2 = 40.7829; Lon2 = -73.9654
        Expected = 3
    }
)

foreach ($test in $testCases) {
    $distance = Calculate-HaversineDistance $test.Lat1 $test.Lon1 $test.Lat2 $test.Lon2
    $carbon = $distance * 200 # 200g/km
    $tolerance = $test.Expected * 0.15 # 15% tolerance
    $passed = [Math]::Abs($distance - $test.Expected) -le $tolerance
    
    Log-Test $test.Name $passed "Calculated: $([Math]::Round($distance, 2)) km, Carbon: $([Math]::Round($carbon, 0))g"
}

# Test 6: Database Verification
Write-Host "`n[Test 6] Database Verification" -ForegroundColor Cyan
Write-Host "-------------------------------" -ForegroundColor Cyan

$dbPassword = "12102002"
$env:PGPASSWORD = $dbPassword

try {
    # Check location_logs table
    $query1 = "SELECT COUNT(*) as count FROM location_logs WHERE job_id = $JobId;"
    $result1 = psql -U postgres -d greencart -t -c $query1 2>&1
    
    if ($result1 -match '\d+') {
        $count = [int]($result1.Trim())
        Log-Test "Location Logs Count" ($count -gt 0) "Found $count GPS points in database"
    } else {
        Log-Test "Location Logs Count" $false "Could not query database"
    }

    # Check delivery_jobs table
    $query2 = "SELECT COUNT(*) as count FROM delivery_jobs;"
    $result2 = psql -U postgres -d greencart -t -c $query2 2>&1
    
    if ($result2 -match '\d+') {
        $count = [int]($result2.Trim())
        Log-Test "Delivery Jobs Count" ($count -ge 0) "Found $count delivery jobs in database"
    } else {
        Log-Test "Delivery Jobs Count" $false "Could not query database"
    }
} catch {
    Log-Test "Database Connection" $false "PostgreSQL not accessible: $($_.Exception.Message)"
}

# Summary
Write-Host "`n========================================" -ForegroundColor Green
Write-Host "Test Summary" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green

$passed = ($TestResults | Where-Object { $_.Status -like "*PASS*" }).Count
$failed = ($TestResults | Where-Object { $_.Status -like "*FAIL*" }).Count
$total = $TestResults.Count

Write-Host "`nTotal Tests: $total" -ForegroundColor White
Write-Host "Passed: $passed" -ForegroundColor Green
Write-Host "Failed: $failed" -ForegroundColor Red
Write-Host "`nSuccess Rate: $([Math]::Round(($passed/$total)*100, 2))%" -ForegroundColor Cyan

# Export results
$reportFile = "test-results-$(Get-Date -Format 'yyyyMMdd-HHmmss').csv"
$TestResults | Export-Csv -Path $reportFile -NoTypeInformation
Write-Host "`nDetailed results saved to: $reportFile" -ForegroundColor Gray

Write-Host "`n========================================`n" -ForegroundColor Green
