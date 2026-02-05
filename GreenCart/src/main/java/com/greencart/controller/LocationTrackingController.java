package com.greencart.controller;

import com.greencart.model.DeliveryJob;
import com.greencart.model.LocationLog;
import com.greencart.repository.LocationLogRepository;
import com.greencart.service.DeliveryJobService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for GPS location tracking (Story 1.1)
 * Receives location updates from delivery partner's device
 */
@RestController
@RequestMapping("/api/v1/location")
public class LocationTrackingController {

    private final LocationLogRepository locationLogRepository;
    private final DeliveryJobService deliveryJobService;

    public LocationTrackingController(LocationLogRepository locationLogRepository,
                                     DeliveryJobService deliveryJobService) {
        this.locationLogRepository = locationLogRepository;
        this.deliveryJobService = deliveryJobService;
    }

    /**
     * Story 1.1: Receive GPS coordinates from delivery partner's device
     * POST /api/v1/location/update
     * 
     * Expected request body:
     * {
     *   "jobId": 1,
     *   "latitude": 42.3601,
     *   "longitude": -71.0589
     * }
     */
    @PostMapping("/update")
    public ResponseEntity<Map<String, Object>> updateLocation(@RequestBody Map<String, Object> payload) {
        try {
            // Extract data from request
            Long jobId = Long.valueOf(payload.get("jobId").toString());
            Double latitude = Double.valueOf(payload.get("latitude").toString());
            Double longitude = Double.valueOf(payload.get("longitude").toString());

            // Verify job exists and is active
            DeliveryJob job = deliveryJobService.getJobById(jobId);
            if (job == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Job not found"
                ));
            }

            if (!job.isActive()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Job is not active"
                ));
            }

            // Save location to database (fast write)
            LocationLog log = new LocationLog(jobId, latitude, longitude);
            locationLogRepository.save(log);

            // Return success response
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Location logged successfully");
            response.put("timestamp", log.getTimestamp());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "message", "Error logging location: " + e.getMessage()
            ));
        }
    }

    /**
     * Get location history for a job (for debugging/admin)
     */
    @GetMapping("/job/{jobId}")
    public ResponseEntity<?> getLocationHistory(@PathVariable Long jobId) {
        try {
            var locations = locationLogRepository.findByJobId(jobId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "jobId", jobId,
                "totalPoints", locations.size(),
                "locations", locations
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
}
