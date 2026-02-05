package com.greencart.service;

import com.greencart.model.User;
import com.greencart.repository.SystemSettingsRepository;
import com.greencart.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PointsRedemptionService {
    
    private final SystemSettingsRepository settingsRepository;
    private final UserRepository userRepository;

    public PointsRedemptionService(SystemSettingsRepository settingsRepository, UserRepository userRepository) {
        this.settingsRepository = settingsRepository;
        this.userRepository = userRepository;
    }

    /**
     * Story 3.1 - Calculate dollar value of user's eco points
     */
    public BigDecimal calculatePointsValue(int points) {
        return settingsRepository.pointsToDollars(points);
    }

    /**
     * Story 3.3 & 3.4 - Process points redemption
     * Returns the discount amount applied
     */
    public BigDecimal redeemPoints(User user, int pointsToRedeem) {
        // Validate user has enough points
        if (user.getEcoPoints() < pointsToRedeem) {
            throw new IllegalArgumentException("Insufficient eco points. Available: " + user.getEcoPoints() + ", Requested: " + pointsToRedeem);
        }

        // Calculate discount amount
        BigDecimal discountAmount = calculatePointsValue(pointsToRedeem);

        // Deduct points from user
        user.setEcoPoints(user.getEcoPoints() - pointsToRedeem);
        userRepository.update(user);

        return discountAmount;
    }

    /**
     * Calculate maximum points that can be redeemed for a given order total
     */
    public int calculateMaxRedeemablePoints(User user, BigDecimal orderTotal) {
        // Get user's available points
        int availablePoints = user.getEcoPoints();
        
        // Calculate points equivalent to order total
        int maxPointsForTotal = settingsRepository.dollarsToPoints(orderTotal);
        
        // Return the smaller of the two
        return Math.min(availablePoints, maxPointsForTotal);
    }

    /**
     * Get the current redemption rate (e.g., 100 points = $1.00)
     */
    public int getRedemptionRate() {
        return settingsRepository.getEcoPointRedemptionRate();
    }

    /**
     * Check if user can redeem any points
     */
    public boolean canRedeemPoints(User user) {
        return user.getEcoPoints() > 0;
    }

    /**
     * Get formatted redemption rate message
     */
    public String getRedemptionRateMessage() {
        int rate = getRedemptionRate();
        return rate + " points = $1.00";
    }
}
