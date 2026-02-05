@echo off
REM GreenCart GPS Tracking API Test Script
REM Simple curl-based tests for API endpoints

echo ========================================
echo GreenCart GPS Tracking API Tests
echo ========================================
echo.

set BASE_URL=http://localhost:8080
set JOB_ID=1

REM Test 1: Health Check
echo [Test 1] Server Health Check
echo -----------------------------
curl -s -o nul -w "Status: %%{http_code}\n" %BASE_URL%/
echo.

REM Test 2: Login Page
echo [Test 2] Login Page Accessibility
echo ----------------------------------
curl -s -o nul -w "Status: %%{http_code}\n" %BASE_URL%/login
echo.

REM Test 3: Send GPS Location (Point 1)
echo [Test 3] Send GPS Location Updates
echo -----------------------------------
echo Sending GPS Point 1: Times Square
curl -X POST %BASE_URL%/api/v1/location/update ^
  -H "Content-Type: application/json" ^
  -d "{\"jobId\": %JOB_ID%, \"latitude\": 40.7128, \"longitude\": -74.0060}"
echo.
timeout /t 2 /nobreak >nul

echo Sending GPS Point 2: Midtown
curl -X POST %BASE_URL%/api/v1/location/update ^
  -H "Content-Type: application/json" ^
  -d "{\"jobId\": %JOB_ID%, \"latitude\": 40.7489, \"longitude\": -73.9680}"
echo.
timeout /t 2 /nobreak >nul

echo Sending GPS Point 3: Central Park
curl -X POST %BASE_URL%/api/v1/location/update ^
  -H "Content-Type: application/json" ^
  -d "{\"jobId\": %JOB_ID%, \"latitude\": 40.7829, \"longitude\": -73.9654}"
echo.
timeout /t 2 /nobreak >nul

echo Sending GPS Point 4: Upper West Side
curl -X POST %BASE_URL%/api/v1/location/update ^
  -H "Content-Type: application/json" ^
  -d "{\"jobId\": %JOB_ID%, \"latitude\": 40.8008, \"longitude\": -73.9658}"
echo.
timeout /t 2 /nobreak >nul

echo Sending GPS Point 5: Bronx
curl -X POST %BASE_URL%/api/v1/location/update ^
  -H "Content-Type: application/json" ^
  -d "{\"jobId\": %JOB_ID%, \"latitude\": 40.8298, \"longitude\": -73.9256}"
echo.

REM Test 4: Get Location History
echo.
echo [Test 4] Get Location History
echo ------------------------------
curl -X GET %BASE_URL%/api/v1/location/job/%JOB_ID%
echo.
echo.

REM Test 5: Database Check (requires psql)
echo [Test 5] Database Verification
echo -------------------------------
set PGPASSWORD=12102002
psql -U postgres -d greencart -c "SELECT COUNT(*) as gps_points FROM location_logs WHERE job_id = %JOB_ID%;" 2>nul
if errorlevel 1 (
    echo Note: psql not found or database not accessible
) else (
    echo Database check completed
)
echo.

echo ========================================
echo Tests Completed!
echo ========================================
echo.
echo Next Steps:
echo 1. Check application logs
echo 2. View admin delivery report: %BASE_URL%/admin/delivery-report
echo 3. Run PowerShell tests for detailed results: test-scripts\run_tests.ps1
echo.
pause
