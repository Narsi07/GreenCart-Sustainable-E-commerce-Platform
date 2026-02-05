# 🌍 How to Check Location-Based Carbon Footprint

## Quick Start Guide

### Overview
The GPS-based carbon tracking system calculates **actual carbon emissions** from real delivery routes using GPS coordinates, then compares them with estimated values.

---

## 📋 Step-by-Step Testing Process

### **STEP 1: Create a Delivery Job (Admin)**

1. **Login as Admin**
   ```
   URL: http://localhost:8080/login
   Email: admin@greencart.com
   Password: admin123
   ```

2. **Navigate to Delivery Jobs**
   - Click "⚙️ Admin" dropdown in navigation
   - Select "🚚 Manage Delivery Jobs"
   - Click "➕ Create New Job"

3. **Create Test Job**
   - **Select Order**: Choose any order from the dropdown
   - **Delivery Partner**: Choose a delivery partner
   - **Estimated Distance**: Enter `5.0` km
   - Click "✓ Create Delivery Job"
   
   ✅ **Result**: Job created with estimated carbon = 1000g (5 km × 200g/km)

---

### **STEP 2: Start GPS Tracking (Delivery Partner)**

1. **Login as Delivery Partner**
   - Logout from admin
   - Login with delivery partner credentials
   - Go to: http://localhost:8080/delivery/dashboard

2. **View Your Jobs**
   - See "Available Jobs" section
   - Your assigned job shows with status: PENDING

3. **Start Tracking**
   - Click "Start Delivery" button
   - Browser redirects to GPS tracking page
   - **IMPORTANT**: Allow GPS access when browser prompts

4. **GPS Tracking Active**
   - See current GPS coordinates displayed
   - "GPS Points Logged" counter starts at 0
   - Every 30 seconds:
     - Location is captured
     - Sent to server: `POST /api/v1/location/update`
     - Counter increments
     - "Last Update" timestamp refreshes

---

### **STEP 3: Simulate Movement (Testing)**

**Option A: Desktop Browser (Quick Test)**
```javascript
// Open Browser Console (F12)
// Paste this code to simulate movement:

let jobId = 1; // Your job ID
let lat = 40.7128; // Starting latitude (New York)
let lon = -74.0060; // Starting longitude

// Simulate 10 GPS points over ~5km
for(let i = 0; i < 10; i++) {
    setTimeout(() => {
        fetch('/api/v1/location/update', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({
                jobId: jobId,
                latitude: lat + (i * 0.01), // Move north
                longitude: lon + (i * 0.01) // Move east
            })
        }).then(r => r.json()).then(console.log);
    }, i * 3000); // Every 3 seconds
}
```

**Option B: Mobile Device (Realistic Test)**
1. Open application on mobile phone
2. Enable GPS/Location services
3. Actually walk/drive while tracking
4. GPS logs real coordinates as you move

---

### **STEP 4: Complete Delivery**

1. **After Tracking** (Wait 2-3 minutes minimum)
   - Check "GPS Points Logged" shows at least 4-6 points
   - Click "✓ Complete Delivery" button
   - Confirm when prompted

2. **System Processing** (Automatic)
   ```
   ✓ Retrieve all GPS logs from database
   ✓ Calculate distance using Haversine formula
   ✓ Calculate carbon: actualDistance × 200g/km
   ✓ Save to delivery_jobs table
   ✓ Update orders table with actual data
   ✓ Redirect to dashboard
   ```

3. **Success Message**
   - "Delivery completed! Carbon footprint calculated from GPS data."

---

### **STEP 5: View Results (Multiple Perspectives)**

#### **A. Admin Delivery Report** 📊
1. Login as admin
2. Navigate: Admin → "📊 Delivery Report"
3. **See Analytics**:
   - Total Estimated Carbon (sum of all jobs)
   - Total Actual Carbon (from GPS tracking)
   - Accuracy Percentage
   - Per-job breakdown table

**Example Output**:
```
Total Estimated: 5,000g CO₂
Total Actual: 5,234g CO₂
Accuracy: 95.5%

Job #1: 1,000g → 1,123g (89.0% accuracy)
Job #2: 2,000g → 2,089g (95.7% accuracy)
```

#### **B. Buyer Order History** 🛍️
1. Login as the buyer who placed the order
2. Navigate: "📦 My Orders"
3. **Find Your Order**:
   - Before completion: Shows "🟡 Estimated" badge
   - After completion: Shows "✓ Actual" badge
   - Displays both values for comparison

**Example Display**:
```
🌍 Carbon Footprint:
✓ Actual: 1.12 kg CO₂
(Estimated: 1.00 kg CO₂)
```

#### **C. Admin Job Management** 🚚
1. Navigate: Admin → "🚚 Manage Delivery Jobs"
2. **View All Jobs Table**:

| Job ID | Status    | Est. Distance | Act. Distance | Est. Carbon | Act. Carbon |
|--------|-----------|---------------|---------------|-------------|-------------|
| 1      | COMPLETED | 5.0 km        | 5.6 km        | 1000g       | 1120g       |
| 2      | ACTIVE    | 3.5 km        | -             | 700g        | -           |
| 3      | PENDING   | 7.2 km        | -             | 1440g       | -           |

---

## 🔍 How to Verify Carbon Calculation

### **Formula Used**
```
Actual Carbon (g CO₂) = Actual Distance (km) × 200g/km
```

### **Distance Calculation** (Haversine Formula)
For each pair of consecutive GPS points:
```
1. Convert lat/lon to radians
2. Apply Haversine formula:
   a = sin²(Δlat/2) + cos(lat₁) × cos(lat₂) × sin²(Δlon/2)
   c = 2 × atan2(√a, √(1−a))
   distance = R × c  (R = 6371 km, Earth radius)
3. Sum all distances between points
```

### **Example Calculation**
```
GPS Point 1: (40.7128°N, 74.0060°W)
GPS Point 2: (40.7228°N, 74.0160°W)
GPS Point 3: (40.7328°N, 74.0260°W)

Distance 1→2: 1.2 km
Distance 2→3: 1.3 km
Total: 2.5 km

Carbon: 2.5 km × 200g/km = 500g CO₂
```

---

## 🗄️ Database Verification

### **Check GPS Logs**
```sql
-- View all location logs for a delivery job
SELECT 
    id,
    job_id,
    latitude,
    longitude,
    timestamp
FROM location_logs
WHERE job_id = 1
ORDER BY timestamp;
```

### **Check Delivery Job Results**
```sql
-- View completed deliveries with calculations
SELECT 
    id,
    order_id,
    status,
    estimated_distance,
    actual_distance,
    estimated_carbon,
    actual_carbon,
    (actual_distance - estimated_distance) as distance_diff,
    completed_at
FROM delivery_jobs
WHERE status = 'COMPLETED';
```

### **Check Order Carbon Data**
```sql
-- View orders with actual carbon footprint
SELECT 
    id,
    buyer_id,
    carbon_footprint as estimated_kg,
    actual_carbon as actual_g,
    actual_distance,
    status
FROM orders
WHERE actual_carbon IS NOT NULL;
```

---

## 🧪 Testing Scenarios

### **Scenario 1: Perfect Estimation**
- Create job with 5 km estimate
- Drive exactly 5 km
- **Expected**: Actual = 5.0 km, Carbon = 1000g, Accuracy = 100%

### **Scenario 2: Traffic Detour**
- Create job with 5 km estimate
- Take longer route due to traffic (7 km actual)
- **Expected**: Actual = 7.0 km, Carbon = 1400g, Accuracy = 71.4%

### **Scenario 3: Shortcut**
- Create job with 8 km estimate
- Find shortcut (5 km actual)
- **Expected**: Actual = 5.0 km, Carbon = 1000g, Accuracy = 160%

### **Scenario 4: Stationary Test**
- Create job, start tracking
- Don't move (desktop testing)
- **Expected**: Actual ≈ 0.01 km (GPS drift), minimal carbon

---

## ⚠️ Troubleshooting

### **GPS Not Working**
❌ **Problem**: Browser doesn't request location permission
✅ **Solution**: 
- Use `localhost` (HTTPS not required)
- Check browser settings → Privacy → Location
- Try Chrome/Firefox (best GPS support)
- Must be on GPS tracking page (`/delivery/run/{id}`)

### **No GPS Points Logged**
❌ **Problem**: Counter stays at 0
✅ **Solution**:
- Open browser console (F12)
- Check for JavaScript errors
- Verify: `POST /api/v1/location/update` returns `{success: true}`
- Ensure job status is ACTIVE

### **Actual Distance is Zero**
❌ **Problem**: Completion shows 0 km
✅ **Solution**:
- Need at least 2 GPS points for distance calculation
- Wait longer before completing (2-3 minutes minimum)
- Check database: `SELECT COUNT(*) FROM location_logs WHERE job_id = X`

### **Inaccurate Distance**
❌ **Problem**: Distance doesn't match expected
✅ **Solution**:
- GPS accuracy varies (indoor = poor, outdoor = good)
- Need more GPS points for accuracy (longer tracking time)
- Mobile device > Desktop for realistic testing

---

## 📊 Understanding the Results

### **Accuracy Percentage**
```
Accuracy = (1 - |Estimated - Actual| / Actual) × 100%

Examples:
- Estimated: 5 km, Actual: 5 km → 100% (perfect)
- Estimated: 5 km, Actual: 6 km → 83.3% (underestimated)
- Estimated: 5 km, Actual: 4 km → 125% (overestimated)
```

### **Color Coding (Admin Report)**
- 🟢 **Green (>95%)**: Excellent estimation
- 🟡 **Yellow (85-95%)**: Good estimation  
- 🔴 **Red (<85%)**: Needs improvement

---

## 🚀 Quick Testing Checklist

- [ ] Admin created delivery job with estimated distance
- [ ] Delivery partner logged in
- [ ] GPS tracking started successfully
- [ ] Browser allowed location access
- [ ] GPS points counter incrementing
- [ ] Location updates every 30 seconds
- [ ] At least 4-6 GPS points logged
- [ ] Delivery completed successfully
- [ ] Actual distance calculated
- [ ] Actual carbon calculated (distance × 200g/km)
- [ ] Buyer can see actual carbon in orders
- [ ] Admin can see comparison in delivery report
- [ ] Database contains GPS logs and calculations

---

## 🎯 Success Criteria

✅ **System Working Correctly When:**

1. **GPS Tracking**
   - Browser prompts for location permission
   - Coordinates captured every 30 seconds
   - GPS points counter increases
   - No JavaScript errors in console

2. **Distance Calculation**
   - Haversine formula applied to GPS points
   - Distance > 0 for moving deliveries
   - Realistic values (not extremely large/small)

3. **Carbon Calculation**
   - Formula: Distance × 200g/km
   - Stored in database (delivery_jobs + orders)
   - Visible in all three views (admin report, buyer orders, job management)

4. **Data Presentation**
   - Buyer sees "✓ Actual" badge with real carbon
   - Admin sees estimated vs actual comparison
   - Accuracy percentage calculated correctly

---

## 📞 Next Steps

1. **Create Test Users**
   - Admin: `admin@greencart.com` / `admin123`
   - Delivery: Create delivery partner account
   - Buyer: Any user account

2. **Create Test Orders**
   - Place orders as buyer
   - Orders available for delivery assignment

3. **Run End-to-End Test**
   - Follow Steps 1-5 above
   - Verify all checkpoints
   - Check database for data

4. **Analyze Results**
   - Review admin delivery report
   - Compare estimated vs actual
   - Identify patterns/trends

---

## 🔗 Key URLs

- **Admin Delivery Jobs**: http://localhost:8080/admin/delivery-jobs
- **Create Job**: http://localhost:8080/admin/delivery-jobs/create
- **Delivery Dashboard**: http://localhost:8080/delivery/dashboard
- **Delivery Report**: http://localhost:8080/admin/delivery-report
- **My Orders**: http://localhost:8080/orders
- **API Endpoint**: POST http://localhost:8080/api/v1/location/update

---

## 📚 Related Documentation

- **Full Testing Guide**: `GPS_TESTING_GUIDE.md`
- **Implementation Docs**: `DELIVERY_TRACKING_IMPLEMENTATION.md`
- **Product Backlog**: See original epic stories
