# 🧪 GPS-Based Carbon Footprint Testing Guide

## Overview
This guide explains how to test the Real-Time Delivery Carbon Tracking feature that uses GPS to calculate actual carbon footprint based on real delivery routes.

## System Architecture

### How It Works
1. **Delivery Job Creation**: Admin creates a delivery job with estimated distance
2. **GPS Tracking**: Delivery partner starts tracking, browser logs GPS coordinates every 30 seconds
3. **Distance Calculation**: System uses Haversine formula to calculate actual distance from GPS points
4. **Carbon Calculation**: Actual carbon = Actual distance × 200g CO₂/km
5. **Comparison**: System compares estimated vs actual carbon footprint

## Testing Flow

### Step 1: Create Test Delivery Job (Admin)

1. **Login as Admin**
   - URL: http://localhost:8080/login
   - Email: `admin@greencart.com`
   - Password: `admin123`

2. **Navigate to Delivery Jobs**
   - Click "⚙️ Admin" in navigation
   - Select "🚚 Manage Delivery Jobs"
   - Click "➕ Create New Job"

3. **Fill Job Details**
   - **Order**: Select any order from dropdown
   - **Delivery Partner**: Choose a delivery partner user
   - **Estimated Distance**: Enter `5.0` km (example)
   - Click "✓ Create Delivery Job"

4. **Expected Result**
   - Job created with status: PENDING
   - Estimated carbon: 1000g CO₂ (5.0 km × 200g/km)

### Step 2: Start GPS Tracking (Delivery Partner)

1. **Login as Delivery Partner**
   - Logout from admin account
   - Login with delivery partner credentials
   - Go to: http://localhost:8080/delivery/dashboard

2. **View Available Jobs**
   - You'll see the job created by admin
   - Status: PENDING

3. **Start Delivery**
   - Click "Start Delivery" button
   - Job status changes to: ACTIVE
   - Browser redirects to GPS tracking page

4. **Allow GPS Access**
   - Browser will prompt: "Allow location access?"
   - Click "Allow" or "Yes"
   - GPS tracking starts automatically

5. **Monitor GPS Tracking**
   - See current coordinates displayed
   - "GPS Points Logged" counter increases
   - "Last Update" timestamp updates every 30 seconds
   - Location data sent to: `POST /api/v1/location/update`

### Step 3: Test GPS Logging

**Option A: Desktop Testing (Stationary)**
- GPS will log same/similar coordinates
- Minimal distance calculated
- Good for testing the flow, not realistic carbon data

**Option B: Mobile Testing (Realistic)**
- Open app on mobile device
- Actually move while tracking (walk, bike, drive)
- GPS logs real coordinates
- Results in realistic distance/carbon calculation

**Option C: Simulate Movement (Developer)**
- Use browser DevTools
- Open Console
- Override geolocation:
```javascript
// Simulate movement
let lat = 40.7128;
let lon = -74.0060;
setInterval(() => {
    lat += 0.001; // Move north
    lon += 0.001; // Move east
    // Manually trigger location update
    fetch('/api/v1/location/update', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({jobId: 1, latitude: lat, longitude: lon})
    });
}, 5000);
```

### Step 4: Complete Delivery

1. **After Tracking**
   - Let it run for at least 2-3 minutes (4-6 GPS points minimum)
   - Click "✓ Complete Delivery" button

2. **System Processing** (Story 2.1-2.4)
   - Retrieves all GPS logs for the job
   - Calculates distance using Haversine formula:
     ```
     Distance = Σ(distance between consecutive GPS points)
     ```
   - Calculates carbon: `actualCarbon = actualDistance × 200g/km`
   - Saves to database (delivery_jobs + orders table)

3. **Expected Result**
   - Job status: COMPLETED
   - Actual distance calculated
   - Actual carbon calculated
   - Redirect to dashboard with success message

### Step 5: View Results

**A. Admin Delivery Report**
1. Login as admin
2. Navigate: Admin → 📊 Delivery Report
3. See comparison:
   - Total Estimated Carbon
   - Total Actual Carbon
   - Accuracy Percentage
   - Per-job breakdown

**B. Buyer Order History**
1. Login as the buyer who placed the order
2. Navigate: 📦 My Orders
3. Find the completed order
4. See carbon footprint:
   - ✓ Badge: "Actual"
   - Actual carbon in kg CO₂
   - Estimated shown for comparison

**C. Admin Job Management**
1. Navigate: Admin → 🚚 Manage Delivery Jobs
2. View all jobs with:
   - Status
   - Estimated vs Actual distance
   - Estimated vs Actual carbon

## Testing Scenarios

### Scenario 1: Accurate Estimation
- **Setup**: Create job with 5 km estimated distance
- **Test**: Drive exactly 5 km route
- **Expected**: Actual ≈ 5 km, accuracy ~100%

### Scenario 2: Underestimation
- **Setup**: Create job with 3 km estimated distance
- **Test**: Drive 5 km route (traffic, detours)
- **Expected**: Actual > Estimated, accuracy < 100%

### Scenario 3: Overestimation
- **Setup**: Create job with 8 km estimated distance
- **Test**: Take shortcut, drive only 5 km
- **Expected**: Actual < Estimated, accuracy > 100%

### Scenario 4: Multiple Deliveries
- **Setup**: Create 3-5 jobs
- **Test**: Complete all with different routes
- **Expected**: Admin report shows aggregate metrics

## Verification Checklist

### GPS Tracking (Story 1.1)
- [ ] Browser prompts for location access
- [ ] GPS coordinates displayed on screen
- [ ] Location logged every 30 seconds
- [ ] GPS point counter increases
- [ ] No errors in browser console
- [ ] REST API returns success: `{"success": true}`

### Distance Calculation (Story 2.1-2.2)
- [ ] All GPS logs retrieved from database
- [ ] Haversine formula calculates distances
- [ ] Total distance summed correctly
- [ ] Distance stored in `delivery_jobs.actual_distance`

### Carbon Calculation (Story 2.3)
- [ ] Carbon = Distance × 200g/km
- [ ] Result stored in `delivery_jobs.actual_carbon`
- [ ] Result also stored in `orders.actual_carbon`

### Data Presentation (Story 3.1-3.2)
- [ ] Buyer sees "✓ Actual" badge in order history
- [ ] Admin report shows estimated vs actual
- [ ] Accuracy percentage calculated correctly
- [ ] Per-job breakdown visible

## Database Verification

### Check GPS Logs
```sql
-- View all location logs for a job
SELECT * FROM location_logs WHERE job_id = 1 ORDER BY timestamp;

-- Count GPS points
SELECT job_id, COUNT(*) as points 
FROM location_logs 
GROUP BY job_id;
```

### Check Delivery Jobs
```sql
-- View all delivery jobs with calculations
SELECT 
    id,
    order_id,
    status,
    estimated_distance,
    actual_distance,
    estimated_carbon,
    actual_carbon
FROM delivery_jobs
WHERE status = 'COMPLETED';
```

### Check Orders
```sql
-- View orders with actual carbon
SELECT 
    id,
    user_id,
    carbon_footprint as estimated_carbon_kg,
    actual_carbon as actual_carbon_g,
    actual_distance
FROM orders
WHERE actual_carbon IS NOT NULL;
```

## API Testing

### REST Endpoint
```bash
# Test location update
curl -X POST http://localhost:8080/api/v1/location/update \
  -H "Content-Type: application/json" \
  -d '{
    "jobId": 1,
    "latitude": 40.7128,
    "longitude": -74.0060
  }'

# Expected response:
# {"success":true,"message":"Location logged successfully","timestamp":"2025-11-02T10:30:00"}
```

### Get Location History
```bash
# View all GPS logs for a job
curl http://localhost:8080/api/v1/location/job/1
```

## Troubleshooting

### GPS Not Working
- **Issue**: Browser doesn't prompt for location
- **Fix**: 
  - Check HTTPS (required for geolocation)
  - Use localhost (allowed without HTTPS)
  - Check browser location permissions
  - Try different browser

### No Distance Calculated
- **Issue**: Actual distance is 0 or NULL
- **Fix**:
  - Check if GPS logs exist: `SELECT * FROM location_logs WHERE job_id = X`
  - Verify at least 2 GPS points logged
  - Check browser console for errors

### Inaccurate Results
- **Issue**: Distance doesn't match expected
- **Fix**:
  - Need more GPS points (longer tracking time)
  - GPS accuracy depends on device/environment
  - Indoor testing may have poor GPS signal

## Best Practices

### For Realistic Testing
1. Use mobile device with good GPS
2. Test outdoors for better signal
3. Track for at least 5-10 minutes
4. Actually move during tracking
5. Compare with Google Maps distance

### For Quick Testing
1. Use desktop browser
2. Simulate coordinates in DevTools
3. Create multiple synthetic GPS points
4. Verify system logic works

### For Demo
1. Pre-create completed jobs with realistic data
2. Show admin report with multiple deliveries
3. Show buyer view with actual vs estimated
4. Highlight accuracy metrics

## Expected Carbon Factors

| Distance | Estimated Carbon (200g/km) |
|----------|----------------------------|
| 1 km     | 200g CO₂                   |
| 5 km     | 1,000g (1 kg) CO₂          |
| 10 km    | 2,000g (2 kg) CO₂          |
| 25 km    | 5,000g (5 kg) CO₂          |
| 50 km    | 10,000g (10 kg) CO₂        |

## Success Criteria

✅ **System is working correctly if:**
- GPS coordinates logged every 30 seconds
- Distance calculated from GPS route
- Carbon calculated as distance × 200g/km
- Actual carbon displayed in buyer's order history
- Admin can see estimated vs actual comparison
- Accuracy percentage calculated correctly

## Next Steps

After successful testing:
1. Create test delivery user accounts
2. Create sample orders for testing
3. Test full workflow end-to-end
4. Verify all three user perspectives (Admin, Delivery Partner, Buyer)
5. Check database for correct data storage
6. Review admin reports for insights
