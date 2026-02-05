# 🧪 Test Scripts - GreenCart GPS Tracking System

## Overview
This directory contains automated test scripts to verify all functionalities of the Real-Time Delivery Carbon Tracking system.

---

## 📂 Test Files

### 1. **test_gps_tracking.html** - Interactive Web-Based Test Suite
A complete browser-based testing interface with visual feedback.

**Features:**
- ✅ API Health Checks
- ✅ GPS Simulation with realistic routes
- ✅ Location History Queries
- ✅ Distance & Carbon Calculation Tests
- ✅ Complete End-to-End Workflow
- ✅ Real-time Activity Log

**How to Run:**
```powershell
# Method 1: Open directly in browser
Start-Process "test_gps_tracking.html"

# Method 2: Via local server (recommended)
python -m http.server 8000
# Then open: http://localhost:8000/test_gps_tracking.html
```

**Usage:**
1. Open the HTML file in your browser
2. Ensure the application is running on http://localhost:8080
3. Configure Job ID and test parameters
4. Click individual test buttons or run E2E test
5. Monitor activity log for detailed results

---

### 2. **run_tests.ps1** - PowerShell Automated Test Script
Command-line test automation for CI/CD integration.

**Features:**
- ✅ Automated test execution
- ✅ Database verification
- ✅ CSV report generation
- ✅ Color-coded console output
- ✅ Success rate calculation

**How to Run:**
```powershell
# Navigate to project root
cd C:\Users\SRIKANTH\OneDrive\Documents\Hackathon

# Run tests
.\test-scripts\run_tests.ps1

# Run with custom job ID
$JobId = 2; .\test-scripts\run_tests.ps1
```

**Requirements:**
- PowerShell 5.1 or higher
- PostgreSQL psql command-line tool (for database tests)
- Application running on http://localhost:8080

---

## 🎯 Test Coverage

### Test 1: Server Health Check
- ✓ Verifies application is running
- ✓ Checks HTTP response codes
- ✓ Validates core endpoints

### Test 2: API Endpoints
- ✓ Login page accessibility
- ✓ Location API availability
- ✓ Response format validation

### Test 3: GPS Location Updates
- ✓ Sends realistic GPS coordinates
- ✓ Simulates delivery route (New York area)
- ✓ Validates API responses
- ✓ Tracks success/failure rates

### Test 4: Location History Query
- ✓ Retrieves GPS logs from database
- ✓ Validates data structure
- ✓ Checks point count accuracy

### Test 5: Distance Calculation
- ✓ Tests Haversine formula implementation
- ✓ Validates known distances (NY to Boston, etc.)
- ✓ Calculates carbon emissions (200g/km)
- ✓ Checks calculation accuracy

### Test 6: Database Verification
- ✓ Verifies location_logs table
- ✓ Checks delivery_jobs table
- ✓ Validates data persistence

---

## 📊 Test Results

### PowerShell Script Output
```
==================================
GreenCart GPS Tracking Test Suite
==================================

[Test 1] Server Health Check
-----------------------------
✅ PASS - Server Running
   Status: 200

[Test 2] API Endpoints Check
-----------------------------
✅ PASS - Login Page
   Status: 200
✅ PASS - Location API
   Status: 200

[Test 3] GPS Location Update API
---------------------------------
   ✓ Sent GPS point: (40.7128, -74.006)
   ✓ Sent GPS point: (40.7489, -73.968)
   ✓ Sent GPS point: (40.7829, -73.9654)
✅ PASS - GPS Location Updates
   Success: 5, Failed: 0

[Test 4] Location History Query
--------------------------------
✅ PASS - Query Location History
   Total points: 5

[Test 5] Distance Calculation (Haversine)
-------------------------------------------
✅ PASS - NY to Boston
   Calculated: 306.42 km, Carbon: 61284g
✅ PASS - Times Square to Central Park
   Calculated: 3.02 km, Carbon: 604g

[Test 6] Database Verification
-------------------------------
✅ PASS - Location Logs Count
   Found 5 GPS points in database
✅ PASS - Delivery Jobs Count
   Found 1 delivery jobs in database

========================================
Test Summary
========================================

Total Tests: 10
Passed: 10
Failed: 0

Success Rate: 100%

Detailed results saved to: test-results-20251102-131520.csv
========================================
```

---

## 🚀 Quick Start Guide

### Step 1: Start the Application
```powershell
cd C:\Users\SRIKANTH\OneDrive\Documents\Hackathon
.\mvnw.cmd spring-boot:run
```

### Step 2: Run Tests

**Option A: Web-Based Tests (Recommended for Development)**
```powershell
# Open in browser
Start-Process "test-scripts\test_gps_tracking.html"
```

**Option B: Command-Line Tests (Recommended for CI/CD)**
```powershell
# Run automated tests
.\test-scripts\run_tests.ps1
```

### Step 3: Review Results
- Check console output for test results
- View CSV report for detailed analysis
- Monitor application logs for errors

---

## 🔧 Configuration

### Modify Test Parameters

**Web-Based Tests (test_gps_tracking.html):**
```javascript
// Line ~40
const config = {
    apiUrl: 'http://localhost:8080',  // API base URL
    jobId: 1,                          // Job ID to test
    duration: 60,                      // Test duration (seconds)
    interval: 5                        // GPS update interval (seconds)
};
```

**PowerShell Tests (run_tests.ps1):**
```powershell
# Line ~10
$BaseUrl = "http://localhost:8080"
$JobId = 1
$TestDuration = 30
$UpdateInterval = 5
```

---

## 📝 Test Scenarios

### Scenario 1: New Delivery Job
```powershell
# 1. Create delivery job via admin UI
# 2. Set Job ID in tests
$JobId = 2

# 3. Run GPS simulation
.\test-scripts\run_tests.ps1

# 4. Verify results in database
$env:PGPASSWORD='12102002'
psql -U postgres -d greencart -c "SELECT * FROM location_logs WHERE job_id = 2;"
```

### Scenario 2: Multiple Jobs Testing
```powershell
# Test multiple jobs in sequence
foreach ($id in 1..5) {
    Write-Host "Testing Job $id"
    $JobId = $id
    .\test-scripts\run_tests.ps1
    Start-Sleep -Seconds 5
}
```

### Scenario 3: Load Testing
```html
<!-- Open multiple browser tabs with test_gps_tracking.html -->
<!-- Run GPS simulation in each tab with different Job IDs -->
<!-- Monitor server performance -->
```

---

## 🐛 Troubleshooting

### Issue: "Server is not running"
**Solution:**
```powershell
# Start the application
cd C:\Users\SRIKANTH\OneDrive\Documents\Hackathon
.\mvnw.cmd spring-boot:run

# Wait for "Started GreenCartApplication"
# Then re-run tests
```

### Issue: "Job not found" in GPS tests
**Solution:**
```powershell
# Create delivery job first via admin UI
# Or use existing job ID
# Update Job ID in test configuration
```

### Issue: Database tests fail
**Solution:**
```powershell
# Verify PostgreSQL is running
Get-Service -Name postgresql*

# Test database connection
$env:PGPASSWORD='12102002'
psql -U postgres -d greencart -c "SELECT 1;"

# Check if tables exist
psql -U postgres -d greencart -c "\dt"
```

### Issue: CORS errors in browser
**Solution:**
- Use http://localhost:8080 (not 127.0.0.1)
- Check SecurityConfig allows /api/v1/location/**
- Disable browser extensions (ad blockers)

---

## 📈 Continuous Integration

### GitHub Actions Example
```yaml
name: GPS Tracking Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: windows-latest
    steps:
      - uses: actions/checkout@v2
      
      - name: Setup Java
        uses: actions/setup-java@v2
        with:
          java-version: '17'
      
      - name: Start Application
        run: .\mvnw.cmd spring-boot:run &
      
      - name: Wait for Server
        run: Start-Sleep -Seconds 30
      
      - name: Run Tests
        run: .\test-scripts\run_tests.ps1
      
      - name: Upload Results
        uses: actions/upload-artifact@v2
        with:
          name: test-results
          path: test-results-*.csv
```

---

## 📚 Additional Resources

- **GPS Testing Guide**: `../GPS_TESTING_GUIDE.md`
- **Carbon Footprint Guide**: `../HOW_TO_CHECK_CARBON_FOOTPRINT.md`
- **Implementation Docs**: `../DELIVERY_TRACKING_IMPLEMENTATION.md`

---

## ✅ Success Criteria

Tests are passing when:
- ✅ All API endpoints return 200 OK
- ✅ GPS locations are successfully logged
- ✅ Location history can be retrieved
- ✅ Distance calculations are within 15% tolerance
- ✅ Database contains expected records
- ✅ No errors in application logs

---

## 🎯 Next Steps

1. **Run Manual Tests**: Follow `GPS_TESTING_GUIDE.md`
2. **Create Test Data**: Use admin UI to create delivery jobs
3. **Run Automated Tests**: Execute test scripts
4. **Verify Results**: Check admin reports and database
5. **Fix Issues**: Review logs and adjust as needed

---

## 📞 Support

For issues or questions:
1. Check troubleshooting section
2. Review application logs
3. Verify database state
4. Check test configuration

**Happy Testing! 🚀**
