package com.greencart.controller;

import com.greencart.model.DeliveryRun;
import com.greencart.model.Order;
import com.greencart.repository.DeliveryRunRepository;
import com.greencart.repository.OrderRepository;
import com.greencart.service.DeliveryOptimizationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/delivery")
public class DeliveryController {
    private final OrderRepository orderRepository;
    private final DeliveryRunRepository deliveryRunRepository;
    private final DeliveryOptimizationService optimizationService;

    public DeliveryController(OrderRepository orderRepository,
                             DeliveryRunRepository deliveryRunRepository,
                             DeliveryOptimizationService optimizationService) {
        this.orderRepository = orderRepository;
        this.deliveryRunRepository = deliveryRunRepository;
        this.optimizationService = optimizationService;
    }

    @GetMapping("/jobs")
    public String availableJobs(Model model) {
        // Optimize community pickup orders first
        optimizationService.optimizeCommunityPickupOrders();
        
        // Get individual delivery jobs
        List<Order> individualJobs = orderRepository.findAvailableDeliveries();
        
        // Get batched delivery runs
        List<DeliveryRun> deliveryRuns = optimizationService.getDeliveryRunsWithOrders();
        
        model.addAttribute("jobs", individualJobs);
        model.addAttribute("deliveryRuns", deliveryRuns);
        return "delivery/jobs";
    }

    @PostMapping("/claim/{orderId}")
    public String claimJob(@PathVariable Long orderId) {
        Long partnerId = 3L; // Mock delivery partner ID
        orderRepository.claimDelivery(orderId, partnerId);
        return "redirect:/delivery/jobs";
    }

    @PostMapping("/claim-run/{runId}")
    public String claimDeliveryRun(@PathVariable Long runId) {
        Long partnerId = 3L; // Mock delivery partner ID
        deliveryRunRepository.assignPartnerToRun(runId, partnerId);
        return "redirect:/delivery/jobs";
    }
}
