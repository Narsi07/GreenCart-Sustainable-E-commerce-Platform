package com.greencart.service;

import com.greencart.model.LocationLog;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DistanceService {

    /**
     * Calculate total distance traveled using Haversine formula
     * @param locations List of GPS coordinates in chronological order
     * @return Total distance in kilometers
     */
    public double calculateTotalDistance(List<LocationLog> locations) {
        if (locations == null || locations.size() < 2) {
            return 0.0;
        }

        double totalDistance = 0.0;
        for (int i = 0; i < locations.size() - 1; i++) {
            LocationLog current = locations.get(i);
            LocationLog next = locations.get(i + 1);
            totalDistance += calculateDistance(
                current.getLatitude(), current.getLongitude(),
                next.getLatitude(), next.getLongitude()
            );
        }
        return totalDistance;
    }

    /**
     * Calculate distance between two GPS coordinates using Haversine formula
     * @param lat1 Latitude of first point
     * @param lon1 Longitude of first point
     * @param lat2 Latitude of second point
     * @param lon2 Longitude of second point
     * @return Distance in kilometers
     */
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS_KM = 6371; // Radius of Earth in kilometers

        // Convert latitude and longitude from degrees to radians
        double lat1Rad = Math.toRadians(lat1);
        double lon1Rad = Math.toRadians(lon1);
        double lat2Rad = Math.toRadians(lat2);
        double lon2Rad = Math.toRadians(lon2);

        // Calculate differences
        double dLat = lat2Rad - lat1Rad;
        double dLon = lon2Rad - lon1Rad;

        // Haversine formula
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // Calculate distance
        double distance = EARTH_RADIUS_KM * c;
        
        return distance;
    }

    /**
     * Estimate distance between two addresses (simplified)
     * In a real system, this would use a geocoding API
     * For hackathon, we'll use a simple heuristic
     */
    public double estimateDistance(String pickupAddress, String deliveryAddress) {
        // Simplified estimation - in reality, use Google Maps Distance Matrix API
        // For demo: assume average delivery is 5km
        return 5.0;
    }
}
