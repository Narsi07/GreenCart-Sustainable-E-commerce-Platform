package com.greencart.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CommunityGoal {
    private Long id;
    private String title;
    private Integer sdgNumber;
    private String sdgName;
    private String description;
    private BigDecimal targetAmount;
    private BigDecimal currentAmount;
    private String status; // INACTIVE, ACTIVE, COMPLETED
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public CommunityGoal() {
        this.currentAmount = BigDecimal.ZERO;
        this.status = "INACTIVE";
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Integer getSdgNumber() { return sdgNumber; }
    public void setSdgNumber(Integer sdgNumber) { this.sdgNumber = sdgNumber; }

    public String getSdgName() { return sdgName; }
    public void setSdgName(String sdgName) { this.sdgName = sdgName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getTargetAmount() { return targetAmount; }
    public void setTargetAmount(BigDecimal targetAmount) { this.targetAmount = targetAmount; }

    public BigDecimal getCurrentAmount() { return currentAmount; }
    public void setCurrentAmount(BigDecimal currentAmount) { this.currentAmount = currentAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    // Helper methods
    public int getProgressPercentage() {
        if (targetAmount == null || targetAmount.compareTo(BigDecimal.ZERO) == 0) {
            return 0;
        }
        return currentAmount.multiply(BigDecimal.valueOf(100))
                .divide(targetAmount, 0, BigDecimal.ROUND_DOWN)
                .intValue();
    }

    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }
}
