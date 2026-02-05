package com.greencart.controller;

import com.greencart.model.CartItem;
import com.greencart.model.Order;
import com.greencart.model.OrderItem;
import com.greencart.model.User;
import com.greencart.repository.CartRepository;
import com.greencart.repository.OrderRepository;
import com.greencart.repository.UserRepository;
import com.greencart.repository.SystemSettingsRepository;
import com.greencart.service.CarbonFootprintService;
import com.greencart.service.CommunityGoalService;
import com.greencart.service.PointsRedemptionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CartController {
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CarbonFootprintService carbonService;
    private final CommunityGoalService goalService;
    private final SystemSettingsRepository settingsRepository;
    private final PointsRedemptionService pointsService;

    public CartController(CartRepository cartRepository, OrderRepository orderRepository,
                          UserRepository userRepository, CarbonFootprintService carbonService,
                          CommunityGoalService goalService, SystemSettingsRepository settingsRepository,
                          PointsRedemptionService pointsService) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.carbonService = carbonService;
        this.goalService = goalService;
        this.settingsRepository = settingsRepository;
        this.pointsService = pointsService;
    }

    @PostMapping("/cart/add")
    @ResponseBody
    public ResponseEntity<Map<String, String>> addToCart(@RequestParam Long productId, 
                           @RequestParam(defaultValue = "1") int quantity,
                           Authentication authentication) {
        Map<String, String> response = new HashMap<>();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            response.put("status", "error");
            response.put("message", "Please login first");
            return ResponseEntity.status(401).body(response);
        }
        
        String email = authentication.getName();
        User user = userRepository.findByEmail(email);
        
        if (user == null) {
            response.put("status", "error");
            response.put("message", "User not found");
            return ResponseEntity.status(404).body(response);
        }
        
        cartRepository.addItem(user.getId(), productId, quantity);
        response.put("status", "success");
        response.put("message", "Product added to cart!");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cart")
    public String viewCart(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        String email = authentication.getName();
        User user = userRepository.findByEmail(email);
        
        if (user == null) {
            return "redirect:/login";
        }
        
        List<CartItem> items = cartRepository.findByBuyerId(user.getId());
        
        BigDecimal total = items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate total carbon footprint
        BigDecimal totalCarbon = BigDecimal.ZERO;
        for (CartItem item : items) {
            double distance = carbonService.estimateDistance("Boston, MA", "Boston, MA");
            BigDecimal itemCarbon = carbonService.calculateFootprint(distance, item.getProductTags());
            totalCarbon = totalCarbon.add(itemCarbon.multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        
        // Story 2.2 - Calculate community goal contribution
        BigDecimal contributionPercentage = settingsRepository.getContributionPercentage();
        BigDecimal contributionAmount = goalService.calculateContribution(total, contributionPercentage);
        
        // Story 3.1 - Calculate eco-points value
        BigDecimal pointsValue = pointsService.calculatePointsValue(user.getEcoPoints());
        int maxRedeemablePoints = pointsService.calculateMaxRedeemablePoints(user, total);
        BigDecimal maxRedeemableValue = pointsService.calculatePointsValue(maxRedeemablePoints);
        
        model.addAttribute("items", items);
        model.addAttribute("total", total);
        model.addAttribute("carbonFootprint", totalCarbon);
        model.addAttribute("ecoPoints", carbonService.calculateEcoPoints(totalCarbon));
        model.addAttribute("contributionAmount", contributionAmount);
        model.addAttribute("contributionPercentage", contributionPercentage);
        model.addAttribute("hasActiveGoal", goalService.hasActiveGoal());
        
        // Story 3.1 - Add points redemption info
        model.addAttribute("userEcoPoints", user.getEcoPoints());
        model.addAttribute("pointsValue", pointsValue);
        model.addAttribute("maxRedeemablePoints", maxRedeemablePoints);
        model.addAttribute("maxRedeemableValue", maxRedeemableValue);
        model.addAttribute("redemptionRate", pointsService.getRedemptionRate());
        model.addAttribute("canRedeemPoints", pointsService.canRedeemPoints(user));
        
        return "cart";
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long cartItemId, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        String email = authentication.getName();
        User user = userRepository.findByEmail(email);
        
        if (user == null) {
            return "redirect:/login";
        }
        
        cartRepository.deleteItem(user.getId(), cartItemId);
        return "redirect:/cart";
    }

    @PostMapping("/cart/checkout")
    public String checkout(@RequestParam(defaultValue = "STANDARD") String deliveryMethod,
                          @RequestParam(required = false) String buyerAddress,
                          @RequestParam(required = false, defaultValue = "false") boolean redeemPoints,
                          @RequestParam(required = false, defaultValue = "0") int pointsToRedeem,
                          Authentication authentication,
                          Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        String email = authentication.getName();
        User user = userRepository.findByEmail(email);
        
        if (user == null) {
            return "redirect:/login";
        }
        
        List<CartItem> items = cartRepository.findByBuyerId(user.getId());
        
        if (items.isEmpty()) {
            return "redirect:/cart";
        }
        
        // Calculate totals
        BigDecimal total = items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalCarbon = BigDecimal.ZERO;
        String sellerLocation = "Boston, MA"; // Default
        for (CartItem item : items) {
            double distance = carbonService.estimateDistance("Boston, MA", "Boston, MA");
            BigDecimal itemCarbon = carbonService.calculateFootprint(distance, item.getProductTags());
            totalCarbon = totalCarbon.add(itemCarbon.multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        
        // Apply 30% reduction for community pickup
        if ("COMMUNITY_PICKUP".equals(deliveryMethod)) {
            totalCarbon = totalCarbon.multiply(BigDecimal.valueOf(0.7));
        }
        
        // Story 2.3 - Calculate and process community goal contribution
        BigDecimal contributionPercentage = settingsRepository.getContributionPercentage();
        BigDecimal contributionAmount = goalService.calculateContribution(total, contributionPercentage);
        
        // Story 3.4 - Process points redemption
        BigDecimal pointsDiscount = BigDecimal.ZERO;
        int actualPointsRedeemed = 0;
        
        if (redeemPoints && pointsToRedeem > 0) {
            try {
                // Validate and calculate discount
                int maxPoints = pointsService.calculateMaxRedeemablePoints(user, total);
                actualPointsRedeemed = Math.min(pointsToRedeem, maxPoints);
                
                if (actualPointsRedeemed > 0) {
                    pointsDiscount = pointsService.redeemPoints(user, actualPointsRedeemed);
                    // Refresh user to get updated points
                    user = userRepository.findByEmail(email);
                }
            } catch (IllegalArgumentException e) {
                model.addAttribute("error", e.getMessage());
                return "redirect:/cart?error=" + e.getMessage();
            }
        }
        
        // Calculate final total
        BigDecimal finalTotal = total.subtract(pointsDiscount);
        if (finalTotal.compareTo(BigDecimal.ZERO) < 0) {
            finalTotal = BigDecimal.ZERO;
        }
        
        // Create order
        Order order = new Order();
        order.setBuyerId(user.getId());
        order.setStatus("AWAITING_PICKUP");
        order.setTotalAmount(finalTotal);
        order.setCarbonFootprint(totalCarbon);
        order.setDeliveryMethod(deliveryMethod);
        order.setBuyerAddress(buyerAddress != null ? buyerAddress : "Boston, MA");
        order.setSellerLocation(sellerLocation);
        order.setContributionAmount(contributionAmount);
        order.setPointsRedeemed(actualPointsRedeemed);
        order.setPointsDiscount(pointsDiscount);
        
        Long orderId = orderRepository.createOrder(order);
        
        // Story 2.3 - Add contribution to active goal
        if (goalService.hasActiveGoal()) {
            goalService.addContribution(contributionAmount);
        }
        
        // Add eco points for this order
        int earnedPoints = carbonService.calculateEcoPoints(totalCarbon);
        user.setEcoPoints(user.getEcoPoints() + earnedPoints);
        userRepository.update(user);
        
        // Add order items
        for (CartItem item : items) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(orderId);
            orderItem.setProductId(item.getProductId());
            orderItem.setProductName(item.getProductName());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(item.getProductPrice());
            orderRepository.addOrderItem(orderItem);
        }
        
        // Clear cart
        cartRepository.clearCart(user.getId());
        
        return "redirect:/orders";
    }

    @GetMapping("/orders")
    public String viewOrders(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        String email = authentication.getName();
        User user = userRepository.findByEmail(email);
        
        if (user == null) {
            return "redirect:/login";
        }
        
        List<Order> orders = orderRepository.findByBuyerId(user.getId());
        model.addAttribute("orders", orders);
        return "orders";
    }
}
