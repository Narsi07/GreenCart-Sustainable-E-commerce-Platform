package com.greencart.controller;

import com.greencart.model.DeliveryJob;
import com.greencart.model.User;
import com.greencart.repository.UserRepository;
import com.greencart.service.DeliveryJobService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/delivery")
public class DeliveryPartnerController {

    private final DeliveryJobService deliveryJobService;
    private final UserRepository userRepository;

    public DeliveryPartnerController(DeliveryJobService deliveryJobService, UserRepository userRepository) {
        this.deliveryJobService = deliveryJobService;
        this.userRepository = userRepository;
    }

    /**
     * Delivery Partner Dashboard
     */
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        String email = auth.getName();
        User user = userRepository.findByEmail(email);

        List<DeliveryJob> jobs = deliveryJobService.getJobsByPartnerId(user.getId());
        DeliveryJob activeJob = deliveryJobService.getActiveJobForPartner(user.getId());

        model.addAttribute("jobs", jobs);
        model.addAttribute("activeJob", activeJob);
        model.addAttribute("user", user);

        return "delivery/dashboard";
    }

    /**
     * Accept a delivery job assignment
     */
    @PostMapping("/accept/{jobId}")
    public String acceptJob(@PathVariable Long jobId, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            String email = auth.getName();
            User user = userRepository.findByEmail(email);
            
            deliveryJobService.acceptJob(jobId, user.getId());
            redirectAttributes.addFlashAttribute("successMessage", "✅ Job accepted! You can now start the delivery.");
            return "redirect:/delivery/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error accepting job: " + e.getMessage());
            return "redirect:/delivery/dashboard";
        }
    }

    /**
     * Reject a delivery job assignment
     */
    @PostMapping("/reject/{jobId}")
    public String rejectJob(@PathVariable Long jobId, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            String email = auth.getName();
            User user = userRepository.findByEmail(email);
            
            deliveryJobService.rejectJob(jobId, user.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Job rejected successfully.");
            return "redirect:/delivery/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error rejecting job: " + e.getMessage());
            return "redirect:/delivery/dashboard";
        }
    }

    /**
     * Start a delivery job
     */
    @PostMapping("/start/{jobId}")
    public String startJob(@PathVariable Long jobId, RedirectAttributes redirectAttributes) {
        try {
            deliveryJobService.startJob(jobId);
            redirectAttributes.addFlashAttribute("successMessage", "Delivery started! GPS tracking is now active.");
            return "redirect:/delivery/run/" + jobId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error starting delivery: " + e.getMessage());
            return "redirect:/delivery/dashboard";
        }
    }

    /**
     * Story 1.1: Active delivery tracking page
     * This page contains JavaScript for GPS tracking
     */
    @GetMapping("/run/{jobId}")
    public String runDelivery(@PathVariable Long jobId, Model model, RedirectAttributes redirectAttributes) {
        DeliveryJob job = deliveryJobService.getJobById(jobId);
        
        if (job == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Job not found");
            return "redirect:/delivery/dashboard";
        }

        if (!job.isActive()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Job is not active");
            return "redirect:/delivery/dashboard";
        }

        model.addAttribute("job", job);
        return "delivery/delivery-run";
    }

    /**
     * Complete a delivery job
     */
    @PostMapping("/complete/{jobId}")
    public String completeJob(@PathVariable Long jobId, RedirectAttributes redirectAttributes) {
        try {
            deliveryJobService.completeJob(jobId);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Delivery completed! Carbon footprint calculated from GPS data.");
            return "redirect:/delivery/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error completing delivery: " + e.getMessage());
            return "redirect:/delivery/dashboard";
        }
    }
}
