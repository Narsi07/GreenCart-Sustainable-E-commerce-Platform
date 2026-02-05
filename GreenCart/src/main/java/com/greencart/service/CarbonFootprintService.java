package com.greencart.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CarbonFootprintService {
    
    // Simple carbon calculation: kg CO2 per km for delivery
    private static final BigDecimal CO2_PER_KM = new BigDecimal("0.15");
    
    /**
     * Calculate carbon footprint based on delivery distance and product tags.
     * @param distanceKm estimated distance in kilometers
     * @param tags comma-separated sustainability tags
     * @return estimated kg CO2
     */
    public BigDecimal calculateFootprint(double distanceKm, String tags) {
        BigDecimal baseCO2 = CO2_PER_KM.multiply(BigDecimal.valueOf(distanceKm));
        
        // Apply reduction for local/sustainable products
        if (tags != null) {
            if (tags.contains("Local")) {
                baseCO2 = baseCO2.multiply(new BigDecimal("0.5")); // 50% reduction for local
            }
            if (tags.contains("Sustainable") || tags.contains("Organic")) {
                baseCO2 = baseCO2.multiply(new BigDecimal("0.8")); // 20% reduction
            }
        }
        
        return baseCO2.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Simple distance estimator based on location strings.
     * In real app, would use geocoding API.
     */
    public double estimateDistance(String sellerLocation, String buyerLocation) {
        // Mock: return random distance between 5-50 km
        // In production, use Google Maps API or similar
        if (sellerLocation == null || buyerLocation == null) {
            return 20.0; // default
        }
        
        // Simple heuristic: same city = 5km, different = 30km
        if (sellerLocation.equalsIgnoreCase(buyerLocation)) {
            return 5.0;
        }
        return 30.0;
    }
    
    /**
     * Calculate eco-points earned for an order.
     * Points = carbon saved compared to average delivery.
     */
    public int calculateEcoPoints(BigDecimal carbonFootprint) {
        // Award 10 points per kg CO2 saved below average (3kg)
        BigDecimal avgFootprint = new BigDecimal("3.0");
        BigDecimal saved = avgFootprint.subtract(carbonFootprint);
        
        if (saved.compareTo(BigDecimal.ZERO) > 0) {
            return saved.multiply(new BigDecimal("10")).intValue();
        }
        return 0;
    }
}
