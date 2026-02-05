package com.greencart.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {
    private Long id;
    private Long buyerId;
    private String status; // PENDING, AWAITING_PICKUP, OUT_FOR_DELIVERY, DELIVERED
    private BigDecimal totalAmount;
    private BigDecimal carbonFootprint; // kg CO2
    private String deliveryMethod; // STANDARD, COMMUNITY_PICKUP
    private LocalDateTime createdAt;
    private Long deliveryPartnerId;
    private Long deliveryRunId;
    private String buyerAddress;
    private String sellerLocation;
    private BigDecimal contributionAmount; // Amount contributed to community goal
    private Integer pointsRedeemed; // Eco points redeemed
    private BigDecimal pointsDiscount; // Discount from redeemed points
    private BigDecimal actualDistance; // Actual distance from GPS tracking (km)
    private BigDecimal actualCarbon; // Actual carbon from GPS tracking (grams CO2e)

    public Order() {
        this.contributionAmount = BigDecimal.ZERO;
        this.pointsRedeemed = 0;
        this.pointsDiscount = BigDecimal.ZERO;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBuyerId() { return buyerId; }
    public void setBuyerId(Long buyerId) { this.buyerId = buyerId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public BigDecimal getCarbonFootprint() { return carbonFootprint; }
    public void setCarbonFootprint(BigDecimal carbonFootprint) { this.carbonFootprint = carbonFootprint; }

    public String getDeliveryMethod() { return deliveryMethod; }
    public void setDeliveryMethod(String deliveryMethod) { this.deliveryMethod = deliveryMethod; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Long getDeliveryPartnerId() { return deliveryPartnerId; }
    public void setDeliveryPartnerId(Long deliveryPartnerId) { this.deliveryPartnerId = deliveryPartnerId; }

    public Long getDeliveryRunId() { return deliveryRunId; }
    public void setDeliveryRunId(Long deliveryRunId) { this.deliveryRunId = deliveryRunId; }

    public String getBuyerAddress() { return buyerAddress; }
    public void setBuyerAddress(String buyerAddress) { this.buyerAddress = buyerAddress; }

    public String getSellerLocation() { return sellerLocation; }
    public void setSellerLocation(String sellerLocation) { this.sellerLocation = sellerLocation; }

    public BigDecimal getContributionAmount() { return contributionAmount; }
    public void setContributionAmount(BigDecimal contributionAmount) { this.contributionAmount = contributionAmount; }

    public Integer getPointsRedeemed() { return pointsRedeemed; }
    public void setPointsRedeemed(Integer pointsRedeemed) { this.pointsRedeemed = pointsRedeemed; }

    public BigDecimal getPointsDiscount() { return pointsDiscount; }
    public void setPointsDiscount(BigDecimal pointsDiscount) { this.pointsDiscount = pointsDiscount; }

    public BigDecimal getActualDistance() { return actualDistance; }
    public void setActualDistance(BigDecimal actualDistance) { this.actualDistance = actualDistance; }

    public BigDecimal getActualCarbon() { return actualCarbon; }
    public void setActualCarbon(BigDecimal actualCarbon) { this.actualCarbon = actualCarbon; }
}
