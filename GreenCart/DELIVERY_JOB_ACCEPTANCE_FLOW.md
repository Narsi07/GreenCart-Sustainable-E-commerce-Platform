# 🚚 Delivery Job Acceptance Workflow

## Overview
When an admin creates a delivery job, it goes through a multi-stage approval and execution process.

---

## 📋 Status Flow

```
ASSIGNED → PENDING → ACTIVE → COMPLETED
    ↓
CANCELLED (if rejected)
```

---

## 🔄 Complete Workflow

### Step 1: Admin Creates Job
**URL:** http://localhost:8080/admin/delivery-jobs/create

**What Happens:**
- Admin selects an order
- Admin assigns a delivery partner
- Admin enters estimated distance
- System calculates estimated carbon footprint
- **Initial Status:** `ASSIGNED` (⚠️ Warning badge)

---

### Step 2: Delivery Partner Receives Assignment
**URL:** http://localhost:8080/delivery/dashboard

**What Partner Sees:**
- 🟡 **Yellow warning section** at the top showing "New Job Assignments - Action Required"
- Job details:
  - Order ID
  - Pickup address
  - Delivery address
  - Estimated distance & carbon
  - Assignment timestamp

**Partner Actions:**
```
✅ Accept Job → Status changes to PENDING
❌ Reject Job → Status changes to CANCELLED
```

---

### Step 3: After Acceptance (PENDING Status)
**What Happens:**
- Job appears in the main jobs table with 🔵 **PENDING** badge (blue)
- "▶️ Start Delivery" button becomes available
- Partner can begin the delivery when ready

---

### Step 4: Start Delivery (ACTIVE Status)
**Partner Action:** Click "▶️ Start Delivery"

**What Happens:**
- Status changes to `ACTIVE` (🟢 Green badge)
- GPS tracking begins automatically
- Location logged every 30 seconds
- Partner sees "📱 View Live Tracking" button
- Active job card appears at top of dashboard

---

### Step 5: During Delivery (GPS Tracking)
**URL:** http://localhost:8080/delivery/run/{jobId}

**What Happens:**
- Browser requests GPS permission
- JavaScript tracks location every 30 seconds
- Each GPS point sent to: `POST /api/v1/location/update`
- Partner sees real-time tracking info
- "✓ Complete Delivery" button available

---

### Step 6: Complete Delivery
**Partner Action:** Click "✓ Complete Delivery"

**Backend Processing:**
1. Retrieves all GPS logs for this job
2. Calculates actual distance using Haversine formula
3. Calculates actual carbon footprint (distance × 200g/km)
4. Updates order with actual tracking data
5. Status changes to `COMPLETED` (⚫ Gray badge)

---

## 🎯 Status Badge Reference

| Status | Badge Color | Meaning | Available Actions |
|--------|------------|---------|-------------------|
| `ASSIGNED` | 🟡 Yellow | Admin assigned, waiting for partner acceptance | Accept / Reject |
| `PENDING` | 🔵 Blue | Partner accepted, ready to start | Start Delivery |
| `ACTIVE` | 🟢 Green | Delivery in progress, GPS tracking active | Track / Complete |
| `COMPLETED` | ⚫ Gray | Delivery done, carbon calculated | View Results |
| `CANCELLED` | 🔴 Red | Partner rejected the job | None |

---

## 🧪 Testing the Complete Flow

### Test Scenario 1: Happy Path
```
1. Login as admin (admin@greencart.com)
2. Go to: http://localhost:8080/admin/delivery-jobs/create
3. Create a job (select order, partner, distance)
4. Logout

5. Login as delivery partner (delivery@example.com)
6. Go to: http://localhost:8080/delivery/dashboard
7. See the yellow "New Job Assignments" section
8. Click "✅ Accept Job"
9. See confirmation: "✅ Job accepted! You can now start the delivery."
10. Job now shows in table with PENDING status
11. Click "▶️ Start Delivery"
12. GPS tracking page opens
13. Allow location access
14. Move around (or wait for test GPS points)
15. Click "✓ Complete Delivery"
16. See carbon calculation results
```

### Test Scenario 2: Rejection Path
```
1. Admin creates job (ASSIGNED status)
2. Delivery partner logs in
3. Sees new assignment
4. Clicks "❌ Reject Job"
5. Confirms rejection
6. Job status → CANCELLED
7. Job appears in history with red "✗ Rejected" badge
8. Admin can reassign to another partner
```

---

## 🔑 Key Features

### For Delivery Partners:
- ✅ **Transparency:** See all job details before accepting
- ✅ **Control:** Accept or reject based on availability
- ✅ **Clear Status:** Visual indicators for each stage
- ✅ **Easy Tracking:** One-click GPS activation

### For Admins:
- ✅ **Assignment Visibility:** Track acceptance status
- ✅ **Reassignment:** Can assign rejected jobs to others
- ✅ **Monitoring:** See which partners accept/reject jobs
- ✅ **Analytics:** Track acceptance rates

---

## 📊 Database Impact

### Status Transitions in `delivery_jobs` table:
```sql
-- Admin creates job
status = 'ASSIGNED'

-- Partner accepts
UPDATE delivery_jobs SET status = 'PENDING' WHERE id = ?

-- Partner rejects
UPDATE delivery_jobs SET status = 'CANCELLED' WHERE id = ?

-- Partner starts
UPDATE delivery_jobs SET status = 'ACTIVE', started_at = NOW() WHERE id = ?

-- Partner completes
UPDATE delivery_jobs 
SET status = 'COMPLETED', 
    completed_at = NOW(),
    actual_distance = ?,
    actual_carbon = ?
WHERE id = ?
```

---

## 🚀 API Endpoints

### Accept Job
```
POST /delivery/accept/{jobId}
Auth: Required (DELIVERY role)
Action: Changes status ASSIGNED → PENDING
```

### Reject Job
```
POST /delivery/reject/{jobId}
Auth: Required (DELIVERY role)
Action: Changes status ASSIGNED → CANCELLED
```

### Start Job
```
POST /delivery/start/{jobId}
Auth: Required (DELIVERY role)
Action: Changes status PENDING → ACTIVE
```

### Complete Job
```
POST /delivery/complete/{jobId}
Auth: Required (DELIVERY role)
Action: Changes status ACTIVE → COMPLETED
Calculates actual carbon from GPS data
```

---

## ✨ Benefits

1. **Accountability:** Partners explicitly accept responsibility
2. **Flexibility:** Partners can reject if unavailable
3. **Accuracy:** Multi-stage status prevents confusion
4. **Tracking:** Clear audit trail of who accepted what
5. **Quality:** Partners review details before committing

---

## 🔧 Customization Options

### Add Time Limits:
```java
// Reject if not accepted within 30 minutes
if (job.getCreatedAt().plusMinutes(30).isBefore(LocalDateTime.now())) {
    deliveryJobRepository.updateStatus(jobId, DeliveryStatus.CANCELLED);
}
```

### Add Notifications:
```java
// Email/SMS when job assigned
emailService.notifyPartner(job.getDeliveryPartnerId(), 
    "New delivery job #" + job.getId() + " assigned to you");
```

### Add Ratings:
```java
// Track acceptance rate per partner
double acceptanceRate = acceptedJobs / totalAssignedJobs;
```

---

## 📱 Mobile Considerations

- Accept/Reject buttons are large (btn-lg)
- Touch-friendly spacing
- Clear visual hierarchy
- Confirmation dialogs prevent accidental actions
- Mobile-responsive layout

---

**Happy Delivering! 🚚💚🌍**
