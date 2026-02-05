package com.greencart.controller;

import com.greencart.model.CommunityGoal;
import com.greencart.model.SystemSettings;
import com.greencart.repository.SystemSettingsRepository;
import com.greencart.service.CommunityGoalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/goals")
public class AdminGoalController {
    
    private final CommunityGoalService goalService;
    private final SystemSettingsRepository settingsRepository;

    public AdminGoalController(CommunityGoalService goalService, SystemSettingsRepository settingsRepository) {
        this.goalService = goalService;
        this.settingsRepository = settingsRepository;
    }

    /**
     * Story 1.1 & 1.2 - Display goal management page
     */
    @GetMapping
    public String showGoalManagement(Model model) {
        List<CommunityGoal> goals = goalService.getAllGoals();
        CommunityGoal activeGoal = goalService.getActiveGoal();
        
        model.addAttribute("goals", goals);
        model.addAttribute("activeGoal", activeGoal);
        model.addAttribute("newGoal", new CommunityGoal());
        
        return "admin/goals";
    }

    /**
     * Story 1.1 - Create a new community goal
     */
    @PostMapping("/create")
    public String createGoal(@ModelAttribute CommunityGoal goal, RedirectAttributes redirectAttributes) {
        try {
            goalService.createGoal(goal);
            redirectAttributes.addFlashAttribute("success", "Community goal created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create goal: " + e.getMessage());
        }
        return "redirect:/admin/goals";
    }

    /**
     * Story 1.2 - Activate a specific goal
     */
    @PostMapping("/activate/{id}")
    public String activateGoal(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            goalService.activateGoal(id);
            redirectAttributes.addFlashAttribute("success", "Goal activated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to activate goal: " + e.getMessage());
        }
        return "redirect:/admin/goals";
    }

    /**
     * Story 1.3 & 1.4 - Display system settings page
     */
    @GetMapping("/settings")
    public String showSettings(Model model) {
        List<SystemSettings> settings = settingsRepository.findAll();
        model.addAttribute("settings", settings);
        return "admin/settings";
    }

    /**
     * Story 1.3 - Update contribution percentage
     */
    @PostMapping("/settings/contribution")
    public String updateContributionPercentage(@RequestParam("value") String value, RedirectAttributes redirectAttributes) {
        try {
            settingsRepository.updateValue("contribution_percentage", value);
            redirectAttributes.addFlashAttribute("success", "Contribution percentage updated to " + value + "%");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update setting: " + e.getMessage());
        }
        return "redirect:/admin/goals/settings";
    }

    /**
     * Story 1.4 - Update eco-point redemption rate
     */
    @PostMapping("/settings/redemption-rate")
    public String updateRedemptionRate(@RequestParam("value") String value, RedirectAttributes redirectAttributes) {
        try {
            settingsRepository.updateValue("eco_point_redemption_rate", value);
            redirectAttributes.addFlashAttribute("success", "Redemption rate updated to " + value + " points = $1.00");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update setting: " + e.getMessage());
        }
        return "redirect:/admin/goals/settings";
    }

    /**
     * Delete a goal
     */
    @PostMapping("/delete/{id}")
    public String deleteGoal(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            CommunityGoal goal = goalService.getGoalById(id);
            if (goal != null && goal.isActive()) {
                redirectAttributes.addFlashAttribute("error", "Cannot delete an active goal. Deactivate it first.");
            } else {
                goalService.deleteGoal(id);
                redirectAttributes.addFlashAttribute("success", "Goal deleted successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete goal: " + e.getMessage());
        }
        return "redirect:/admin/goals";
    }
}
