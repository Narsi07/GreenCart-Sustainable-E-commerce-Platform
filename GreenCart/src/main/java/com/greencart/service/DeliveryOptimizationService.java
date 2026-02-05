package com.greencart.service;

import com.greencart.model.DeliveryRun;
import com.greencart.model.Order;
import com.greencart.repository.DeliveryRunRepository;
import com.greencart.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DeliveryOptimizationService {
    private final OrderRepository orderRepository;
    private final DeliveryRunRepository deliveryRunRepository;
    private final CarbonFootprintService carbonService;

    // Define community pickup points for different areas
    private static final Map<String, String> AREA_TO_PICKUP_POINT = Map.of(
        "Boston", "Boston Community Hub, 123 Main St",
        "Cambridge", "Cambridge Pickup Center, 456 Mass Ave",
        "Somerville", "Somerville Green Point, 789 Broadway",
        "New York", "NYC Eco Hub, 100 5th Avenue",
        "Brooklyn", "Brooklyn Sustainable Center, 200 Bedford Ave"
    );

    public DeliveryOptimizationService(OrderRepository orderRepository, 
                                      DeliveryRunRepository deliveryRunRepository,
                                      CarbonFootprintService carbonService) {
        this.orderRepository = orderRepository;
        this.deliveryRunRepository = deliveryRunRepository;
        this.carbonService = carbonService;
    }

    /**
     * Groups community pickup orders by geographic area and creates optimized delivery runs
     */
    public void optimizeCommunityPickupOrders() {
        // Find all orders waiting for community pickup
        List<Order> pickupOrders = orderRepository.findPendingCommunityPickups();
        
        if (pickupOrders.isEmpty()) {
            return;
        }

        // Group orders by geographic area (extract city from buyer address)
        Map<String, List<Order>> ordersByArea = groupOrdersByArea(pickupOrders);

        // Create delivery runs for each area
        for (Map.Entry<String, List<Order>> entry : ordersByArea.entrySet()) {
            String area = entry.getKey();
            List<Order> areaOrders = entry.getValue();

            // Only create batch if we have 2+ orders (optimization benefit)
            if (areaOrders.size() >= 2) {
                createOptimizedDeliveryRun(area, areaOrders);
            }
        }
    }

    /**
     * Groups orders by geographic area based on location
     */
    private Map<String, List<Order>> groupOrdersByArea(List<Order> orders) {
        Map<String, List<Order>> grouped = new HashMap<>();
        
        for (Order order : orders) {
            String area = extractAreaFromLocation(order.getBuyerAddress());
            grouped.computeIfAbsent(area, k -> new ArrayList<>()).add(order);
        }
        
        return grouped;
    }

    /**
     * Extract city/area from full address
     */
    private String extractAreaFromLocation(String address) {
        if (address == null) {
            return "Unknown";
        }
        
        // Simple extraction - look for known cities
        for (String city : AREA_TO_PICKUP_POINT.keySet()) {
            if (address.contains(city)) {
                return city;
            }
        }
        
        // Default: extract first word
        String[] parts = address.split(",");
        return parts.length > 0 ? parts[0].trim() : "Unknown";
    }

    /**
     * Creates an optimized delivery run for a batch of orders
     */
    private void createOptimizedDeliveryRun(String area, List<Order> orders) {
        String pickupPoint = AREA_TO_PICKUP_POINT.getOrDefault(area, area + " Pickup Point");
        
        DeliveryRun run = new DeliveryRun(pickupPoint);
        
        // Calculate total distance and carbon savings
        BigDecimal totalDistance = BigDecimal.ZERO;
        BigDecimal totalCarbon = BigDecimal.ZERO;
        
        for (Order order : orders) {
            // Distance from seller to pickup point (shared delivery)
            double distance = carbonService.estimateDistance(
                order.getSellerLocation() != null ? order.getSellerLocation() : "Boston, MA",
                pickupPoint
            );
            totalDistance = totalDistance.add(BigDecimal.valueOf(distance));
            
            // Calculate carbon with 30% reduction for batching
            BigDecimal orderCarbon = carbonService.calculateFootprint(distance, "")
                .multiply(BigDecimal.valueOf(0.7)); // 30% reduction
            totalCarbon = totalCarbon.add(orderCarbon);
        }
        
        run.setTotalDistance(totalDistance);
        run.setEstimatedCarbon(totalCarbon);
        run.setScheduledTime(LocalDateTime.now().plusHours(2)); // Schedule 2 hours from now
        
        // Save delivery run
        Long runId = deliveryRunRepository.createDeliveryRun(run);
        
        // Assign orders to this run
        for (Order order : orders) {
            deliveryRunRepository.addOrderToRun(runId, order.getId());
            run.addOrder(order.getId());
        }
    }

    /**
     * Get delivery runs with order details
     */
    public List<DeliveryRun> getDeliveryRunsWithOrders() {
        List<DeliveryRun> runs = deliveryRunRepository.findPendingRuns();
        
        // Load order IDs for each run
        for (DeliveryRun run : runs) {
            List<Long> orderIds = deliveryRunRepository.findOrdersByRunId(run.getId());
            run.setOrderIds(orderIds);
        }
        
        return runs;
    }

    /**
     * Calculate carbon savings from batched delivery
     */
    public BigDecimal calculateBatchSavings(int orderCount, BigDecimal individualCarbon) {
        // Batching saves ~30% carbon compared to individual deliveries
        BigDecimal totalIndividual = individualCarbon.multiply(BigDecimal.valueOf(orderCount));
        BigDecimal batchedCarbon = totalIndividual.multiply(BigDecimal.valueOf(0.7));
        return totalIndividual.subtract(batchedCarbon);
    }
}
