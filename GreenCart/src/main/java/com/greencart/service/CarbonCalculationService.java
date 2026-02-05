package com.greencart.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CarbonCalculationService {

    // Default emissions factor: 200g CO2e per km (configurable by admin)
    private static final double DEFAULT_EMISSIONS_FACTOR = 200.0; // grams CO2e per km

    /**
     * Calculate carbon footprint based on distance traveled
     * @param distanceKm Distance in kilometers
     * @return Carbon footprint in grams CO2e
     */
    public BigDecimal calculateCarbon(double distanceKm) {
        return calculateCarbon(distanceKm, DEFAULT_EMISSIONS_FACTOR);
    }

    /**
     * Calculate carbon footprint based on distance and custom emissions factor
     * @param distanceKm Distance in kilometers
     * @param emissionsFactor Emissions factor in grams CO2e per km
     * @return Carbon footprint in grams CO2e
     */
    public BigDecimal calculateCarbon(double distanceKm, double emissionsFactor) {
        double carbonGrams = distanceKm * emissionsFactor;
        return BigDecimal.valueOf(carbonGrams).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Get the default emissions factor
     * @return Emissions factor in grams CO2e per km
     */
    public double getEmissionsFactor() {
        return DEFAULT_EMISSIONS_FACTOR;
    }

    /**
     * Convert grams to kilograms
     * @param grams Weight in grams
     * @return Weight in kilograms
     */
    public BigDecimal gramsToKilograms(BigDecimal grams) {
        return grams.divide(BigDecimal.valueOf(1000), 3, RoundingMode.HALF_UP);
    }

    /**
     * Format carbon value for display
     * @param carbonGrams Carbon in grams
     * @return Formatted string (e.g., "850g CO₂" or "1.2kg CO₂")
     */
    public String formatCarbon(BigDecimal carbonGrams) {
        if (carbonGrams == null) {
            return "N/A";
        }
        
        if (carbonGrams.compareTo(BigDecimal.valueOf(1000)) >= 0) {
            // Display in kg if >= 1000g
            BigDecimal kg = gramsToKilograms(carbonGrams);
            return kg.setScale(2, RoundingMode.HALF_UP) + "kg CO₂";
        } else {
            // Display in grams
            return carbonGrams.setScale(0, RoundingMode.HALF_UP) + "g CO₂";
        }
    }
}
