package com.greencart.service;

import com.greencart.model.DeliveryJob;
import com.greencart.model.DeliveryStatus;
import com.greencart.model.LocationLog;
import com.greencart.repository.DeliveryJobRepository;
import com.greencart.repository.LocationLogRepository;
import com.greencart.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DeliveryJobService {

    private final DeliveryJobRepository deliveryJobRepository;
    private final LocationLogRepository locationLogRepository;
    private final DistanceService distanceService;
    private final CarbonCalculationService carbonService;
    private final OrderRepository orderRepository;

    public DeliveryJobService(DeliveryJobRepository deliveryJobRepository,
                            LocationLogRepository locationLogRepository,
                            DistanceService distanceService,
                            CarbonCalculationService carbonService,
                            OrderRepository orderRepository) {
        this.deliveryJobRepository = deliveryJobRepository;
        this.locationLogRepository = locationLogRepository;
        this.distanceService = distanceService;
        this.carbonService = carbonService;
        this.orderRepository = orderRepository;
    }

    /**
     * Create a new delivery job
     */
    public DeliveryJob createJob(Long orderId, Long deliveryPartnerId, String deliveryPartnerName,
                                 String pickupAddress, String deliveryAddress) {
        DeliveryJob job = new DeliveryJob();
        job.setOrderId(orderId);
        job.setDeliveryPartnerId(deliveryPartnerId);
        job.setDeliveryPartnerName(deliveryPartnerName);
        job.setPickupAddress(pickupAddress);
        job.setDeliveryAddress(deliveryAddress);
        job.setStatus(DeliveryStatus.ASSIGNED);

        // Calculate estimated values
        double estimatedDist = distanceService.estimateDistance(pickupAddress, deliveryAddress);
        job.setEstimatedDistance(BigDecimal.valueOf(estimatedDist));
        job.setEstimatedCarbon(carbonService.calculateCarbon(estimatedDist));

        return deliveryJobRepository.create(job);
    }

    /**
     * Accept a delivery job (partner accepts the assignment)
     */
    public void acceptJob(Long jobId, Long partnerId) {
        DeliveryJob job = deliveryJobRepository.findById(jobId);
        
        if (job == null) {
            throw new IllegalArgumentException("Job not found");
        }
        
        if (!job.getDeliveryPartnerId().equals(partnerId)) {
            throw new IllegalArgumentException("This job is not assigned to you");
        }
        
        if (job.getStatus() != DeliveryStatus.ASSIGNED) {
            throw new IllegalStateException("Job is not in ASSIGNED status");
        }
        
        deliveryJobRepository.updateStatus(jobId, DeliveryStatus.PENDING);
    }

    /**
     * Reject a delivery job (partner declines the assignment)
     */
    public void rejectJob(Long jobId, Long partnerId) {
        DeliveryJob job = deliveryJobRepository.findById(jobId);
        
        if (job == null) {
            throw new IllegalArgumentException("Job not found");
        }
        
        if (!job.getDeliveryPartnerId().equals(partnerId)) {
            throw new IllegalArgumentException("This job is not assigned to you");
        }
        
        if (job.getStatus() != DeliveryStatus.ASSIGNED) {
            throw new IllegalStateException("Job is not in ASSIGNED status");
        }
        
        deliveryJobRepository.updateStatus(jobId, DeliveryStatus.CANCELLED);
    }

    /**
     * Start a delivery job (partner begins delivery)
     */
    public void startJob(Long jobId) {
        deliveryJobRepository.startJob(jobId);
    }

    /**
     * Complete a delivery job - Story 2.1, 2.2, 2.3, 2.4
     * This processes all GPS logs and calculates actual carbon footprint
     */
    public void completeJob(Long jobId) {
        // Story 2.1: Retrieve all logged GPS points
        List<LocationLog> locations = locationLogRepository.findByJobId(jobId);

        if (locations.isEmpty()) {
            // No GPS data - use estimated values
            DeliveryJob job = deliveryJobRepository.findById(jobId);
            deliveryJobRepository.completeJob(jobId, job.getEstimatedDistance(), job.getEstimatedCarbon());
            return;
        }

        // Story 2.2: Calculate actual distance using Haversine formula
        double actualDistanceKm = distanceService.calculateTotalDistance(locations);
        BigDecimal actualDistance = BigDecimal.valueOf(actualDistanceKm).setScale(2, BigDecimal.ROUND_HALF_UP);

        // Story 2.3: Apply emissions factor to calculate carbon
        BigDecimal actualCarbon = carbonService.calculateCarbon(actualDistanceKm);

        // Story 2.4: Save to database
        deliveryJobRepository.completeJob(jobId, actualDistance, actualCarbon);

        // Also update the order with actual tracking data (Story 3.1)
        DeliveryJob job = deliveryJobRepository.findById(jobId);
        if (job != null && job.getOrderId() != null) {
            orderRepository.updateActualTrackingData(job.getOrderId(), actualDistance, actualCarbon);
        }

        System.out.println("✅ Delivery Job #" + jobId + " completed:");
        System.out.println("   📍 GPS Points Logged: " + locations.size());
        System.out.println("   🚗 Actual Distance: " + actualDistance + " km");
        System.out.println("   🌍 Actual Carbon: " + carbonService.formatCarbon(actualCarbon));
    }

    /**
     * Get job by ID
     */
    public DeliveryJob getJobById(Long jobId) {
        return deliveryJobRepository.findById(jobId);
    }

    /**
     * Get all jobs for a delivery partner
     */
    public List<DeliveryJob> getJobsByPartnerId(Long partnerId) {
        return deliveryJobRepository.findByDeliveryPartnerId(partnerId);
    }

    /**
     * Get active job for delivery partner
     */
    public DeliveryJob getActiveJobForPartner(Long partnerId) {
        List<DeliveryJob> activeJobs = deliveryJobRepository.findActiveByDeliveryPartnerId(partnerId);
        return activeJobs.isEmpty() ? null : activeJobs.get(0);
    }

    /**
     * Get all jobs (for admin report)
     */
    public List<DeliveryJob> getAllJobs() {
        return deliveryJobRepository.findAll();
    }

    /**
     * Get job for an order
     */
    public DeliveryJob getJobByOrderId(Long orderId) {
        return deliveryJobRepository.findByOrderId(orderId);
    }
}
