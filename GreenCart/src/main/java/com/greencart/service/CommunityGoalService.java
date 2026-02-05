package com.greencart.service;

import com.greencart.model.CommunityGoal;
import com.greencart.repository.CommunityGoalRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CommunityGoalService {
    
    private final CommunityGoalRepository goalRepository;

    public CommunityGoalService(CommunityGoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    /**
     * Create a new community goal
     */
    public Long createGoal(CommunityGoal goal) {
        return goalRepository.create(goal);
    }

    /**
     * Get all community goals
     */
    public List<CommunityGoal> getAllGoals() {
        return goalRepository.findAll();
    }

    /**
     * Get goal by ID
     */
    public CommunityGoal getGoalById(Long id) {
        return goalRepository.findById(id);
    }

    /**
     * Get the currently active goal
     */
    public CommunityGoal getActiveGoal() {
        return goalRepository.findActiveGoal();
    }

    /**
     * Activate a specific goal (Story 1.2)
     */
    public void activateGoal(Long goalId) {
        goalRepository.activateGoal(goalId);
    }

    /**
     * Add contribution to the active goal (Story 2.3)
     * Called automatically when an order is completed
     */
    public void addContribution(BigDecimal amount) {
        goalRepository.addContribution(amount);
    }

    /**
     * Calculate contribution amount based on cart total and system setting
     * Story 2.2 - Calculate contribution for display
     */
    public BigDecimal calculateContribution(BigDecimal cartTotal, BigDecimal contributionPercentage) {
        return cartTotal.multiply(contributionPercentage).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Update an existing goal
     */
    public void updateGoal(CommunityGoal goal) {
        goalRepository.update(goal);
    }

    /**
     * Delete a goal
     */
    public void deleteGoal(Long id) {
        goalRepository.delete(id);
    }

    /**
     * Check if there's an active goal
     */
    public boolean hasActiveGoal() {
        return getActiveGoal() != null;
    }
}
