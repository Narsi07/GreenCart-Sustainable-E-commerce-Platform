package com.greencart.controller;

import com.greencart.model.DeliveryJob;
import com.greencart.model.Order;
import com.greencart.model.User;
import com.greencart.repository.DeliveryJobRepository;
import com.greencart.repository.OrderRepository;
import com.greencart.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

/**
 * Admin controller for managing delivery jobs
 */
@Controller
@RequestMapping("/admin/delivery-jobs")
public class AdminDeliveryJobController {

    private final DeliveryJobRepository deliveryJobRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public AdminDeliveryJobController(DeliveryJobRepository deliveryJobRepository,
                                     OrderRepository orderRepository,
                                     UserRepository userRepository) {
        this.deliveryJobRepository = deliveryJobRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    /**
     * List all delivery jobs
     */
    @GetMapping
    public String listJobs(Model model) {
        List<DeliveryJob> jobs = deliveryJobRepository.findAll();
        model.addAttribute("jobs", jobs);
        return "admin/delivery-jobs";
    }

    /**
     * Show form to create a new delivery job
     */
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        // Get all available orders for delivery
        List<Order> orders = orderRepository.findAvailableDeliveries();
        
        // Get all delivery partners
        List<User> deliveryPartners = userRepository.findAll().stream()
            .filter(u -> u.getRole().equals("DELIVERY"))
            .toList();

        model.addAttribute("orders", orders);
        model.addAttribute("deliveryPartners", deliveryPartners);
        return "admin/delivery-job-create";
    }

    /**
     * Create a new delivery job
     */
    @PostMapping("/create")
    public String createJob(@RequestParam Long orderId,
                          @RequestParam Long deliveryPartnerId,
                          @RequestParam BigDecimal estimatedDistance,
                          RedirectAttributes redirectAttributes) {
        try {
            Order order = orderRepository.findById(orderId);
            User deliveryPartner = userRepository.findAll().stream()
                .filter(u -> u.getId().equals(deliveryPartnerId))
                .findFirst()
                .orElse(null);

            if (order == null || deliveryPartner == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Order or Delivery Partner not found");
                return "redirect:/admin/delivery-jobs/create";
            }

            // Calculate estimated carbon (200g per km)
            BigDecimal estimatedCarbon = estimatedDistance.multiply(new BigDecimal("200"));

            // Create delivery job
            DeliveryJob job = new DeliveryJob();
            job.setOrderId(orderId);
            job.setDeliveryPartnerId(deliveryPartnerId);
            job.setDeliveryPartnerName(deliveryPartner.getEmail()); // Use email as name
            job.setPickupAddress("Store Location"); // You can make this dynamic
            job.setDeliveryAddress(order.getBuyerAddress()); // Use buyerAddress
            job.setEstimatedDistance(estimatedDistance);
            job.setEstimatedCarbon(estimatedCarbon);

            deliveryJobRepository.create(job);

            redirectAttributes.addFlashAttribute("successMessage", 
                "Delivery job created! Assigned to " + deliveryPartner.getEmail());
            return "redirect:/admin/delivery-jobs";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error creating job: " + e.getMessage());
            return "redirect:/admin/delivery-jobs/create";
        }
    }
}
