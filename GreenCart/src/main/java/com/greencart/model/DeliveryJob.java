package com.greencart.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DeliveryJob {
    private Long id;
    private Long orderId;
    private Long deliveryPartnerId;
    private String deliveryPartnerName;
    private String pickupAddress;
    private String deliveryAddress;
    private DeliveryStatus status;
    private BigDecimal estimatedDistance; // in km
    private BigDecimal estimatedCarbon; // in grams CO2e
    private BigDecimal actualDistance; // in km (calculated from GPS)
    private BigDecimal actualCarbon; // in grams CO2e (calculated)
    private LocalDateTime assignedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;

    // Constructors
    public DeliveryJob() {
        this.status = DeliveryStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getDeliveryPartnerId() {
        return deliveryPartnerId;
    }

    public void setDeliveryPartnerId(Long deliveryPartnerId) {
        this.deliveryPartnerId = deliveryPartnerId;
    }

    public String getDeliveryPartnerName() {
        return deliveryPartnerName;
    }

    public void setDeliveryPartnerName(String deliveryPartnerName) {
        this.deliveryPartnerName = deliveryPartnerName;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public void setStatus(DeliveryStatus status) {
        this.status = status;
    }

    public BigDecimal getEstimatedDistance() {
        return estimatedDistance;
    }

    public void setEstimatedDistance(BigDecimal estimatedDistance) {
        this.estimatedDistance = estimatedDistance;
    }

    public BigDecimal getEstimatedCarbon() {
        return estimatedCarbon;
    }

    public void setEstimatedCarbon(BigDecimal estimatedCarbon) {
        this.estimatedCarbon = estimatedCarbon;
    }

    public BigDecimal getActualDistance() {
        return actualDistance;
    }

    public void setActualDistance(BigDecimal actualDistance) {
        this.actualDistance = actualDistance;
    }

    public BigDecimal getActualCarbon() {
        return actualCarbon;
    }

    public void setActualCarbon(BigDecimal actualCarbon) {
        this.actualCarbon = actualCarbon;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Helper methods
    public boolean isActive() {
        return this.status == DeliveryStatus.ACTIVE;
    }

    public boolean isCompleted() {
        return this.status == DeliveryStatus.COMPLETED;
    }

    public boolean hasActualData() {
        return this.actualDistance != null && this.actualCarbon != null;
    }
}
