package com.greencart.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DeliveryRun {
    private Long id;
    private Long deliveryPartnerId;
    private String pickupPointLocation;
    private String status; // PENDING, ASSIGNED, IN_PROGRESS, COMPLETED
    private BigDecimal totalDistance;
    private BigDecimal estimatedCarbon;
    private LocalDateTime scheduledTime;
    private List<Long> orderIds = new ArrayList<>();

    public DeliveryRun() {}

    public DeliveryRun(String pickupPointLocation) {
        this.pickupPointLocation = pickupPointLocation;
        this.status = "PENDING";
        this.totalDistance = BigDecimal.ZERO;
        this.estimatedCarbon = BigDecimal.ZERO;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDeliveryPartnerId() { return deliveryPartnerId; }
    public void setDeliveryPartnerId(Long deliveryPartnerId) { this.deliveryPartnerId = deliveryPartnerId; }

    public String getPickupPointLocation() { return pickupPointLocation; }
    public void setPickupPointLocation(String pickupPointLocation) { this.pickupPointLocation = pickupPointLocation; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getTotalDistance() { return totalDistance; }
    public void setTotalDistance(BigDecimal totalDistance) { this.totalDistance = totalDistance; }

    public BigDecimal getEstimatedCarbon() { return estimatedCarbon; }
    public void setEstimatedCarbon(BigDecimal estimatedCarbon) { this.estimatedCarbon = estimatedCarbon; }

    public LocalDateTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalDateTime scheduledTime) { this.scheduledTime = scheduledTime; }

    public List<Long> getOrderIds() { return orderIds; }
    public void setOrderIds(List<Long> orderIds) { this.orderIds = orderIds; }

    public void addOrder(Long orderId) {
        this.orderIds.add(orderId);
    }

    public int getOrderCount() {
        return orderIds.size();
    }
}
