package com.greencart.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Initializing database schema for Community Goals and Settings...");
        
        try {
            // Create community_goals table
            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS community_goals (" +
                "id BIGSERIAL PRIMARY KEY, " +
                "title VARCHAR(255) NOT NULL, " +
                "sdg_number INTEGER NOT NULL, " +
                "sdg_name VARCHAR(255) NOT NULL, " +
                "description TEXT, " +
                "target_amount DECIMAL(10, 2) NOT NULL, " +
                "current_amount DECIMAL(10, 2) DEFAULT 0.00, " +
                "status VARCHAR(20) DEFAULT 'INACTIVE', " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "completed_at TIMESTAMP)"
            );
            System.out.println("✓ community_goals table created/verified");

            // Create system_settings table
            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS system_settings (" +
                "id BIGSERIAL PRIMARY KEY, " +
                "setting_key VARCHAR(100) UNIQUE NOT NULL, " +
                "setting_value VARCHAR(255) NOT NULL, " +
                "description TEXT, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );
            System.out.println("✓ system_settings table created/verified");

            // Insert default settings
            jdbcTemplate.execute(
                "INSERT INTO system_settings (setting_key, setting_value, description) " +
                "VALUES " +
                "('contribution_percentage', '1.0', 'Percentage of each purchase contributed to active community goal'), " +
                "('eco_point_redemption_rate', '100', 'Number of eco points equal to $1.00') " +
                "ON CONFLICT (setting_key) DO NOTHING"
            );
            System.out.println("✓ Default system settings inserted");

            // Add new columns to orders table
            jdbcTemplate.execute(
                "ALTER TABLE orders ADD COLUMN IF NOT EXISTS contribution_amount DECIMAL(10, 2) DEFAULT 0.00"
            );
            jdbcTemplate.execute(
                "ALTER TABLE orders ADD COLUMN IF NOT EXISTS points_redeemed INTEGER DEFAULT 0"
            );
            jdbcTemplate.execute(
                "ALTER TABLE orders ADD COLUMN IF NOT EXISTS points_discount DECIMAL(10, 2) DEFAULT 0.00"
            );
            System.out.println("✓ Orders table updated with new columns");

            // Add actual_distance and actual_carbon columns to orders table for GPS tracking
            jdbcTemplate.execute(
                "ALTER TABLE orders ADD COLUMN IF NOT EXISTS actual_distance DECIMAL(10, 2)"
            );
            jdbcTemplate.execute(
                "ALTER TABLE orders ADD COLUMN IF NOT EXISTS actual_carbon DECIMAL(10, 2)"
            );
            System.out.println("✓ Orders table updated with GPS tracking columns");

            // Create delivery_jobs table for real-time carbon tracking
            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS delivery_jobs (" +
                "id BIGSERIAL PRIMARY KEY, " +
                "order_id BIGINT NOT NULL, " +
                "delivery_partner_id BIGINT NOT NULL, " +
                "delivery_partner_name VARCHAR(255), " +
                "pickup_address VARCHAR(500), " +
                "delivery_address VARCHAR(500), " +
                "status VARCHAR(20) DEFAULT 'PENDING', " +
                "estimated_distance DECIMAL(10, 2), " +
                "estimated_carbon DECIMAL(10, 2), " +
                "actual_distance DECIMAL(10, 2), " +
                "actual_carbon DECIMAL(10, 2), " +
                "assigned_at TIMESTAMP, " +
                "started_at TIMESTAMP, " +
                "completed_at TIMESTAMP, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );
            System.out.println("✓ delivery_jobs table created/verified");

            // Create location_logs table for GPS tracking
            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS location_logs (" +
                "id BIGSERIAL PRIMARY KEY, " +
                "job_id BIGINT NOT NULL, " +
                "latitude DOUBLE PRECISION NOT NULL, " +
                "longitude DOUBLE PRECISION NOT NULL, " +
                "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );
            jdbcTemplate.execute(
                "CREATE INDEX IF NOT EXISTS idx_location_logs_job_id ON location_logs(job_id)"
            );
            System.out.println("✓ location_logs table created/verified");

            // Create or update admin user
            // First, try to update if exists
            int updated = jdbcTemplate.update(
                "UPDATE users SET password = ?, role = ? WHERE email = ?",
                "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy",
                "ADMIN",
                "admin@greencart.com"
            );
            
            // If no rows updated, insert new admin user
            if (updated == 0) {
                jdbcTemplate.execute(
                    "INSERT INTO users (email, password, role, eco_points, total_carbon_saved) " +
                    "VALUES ('admin@greencart.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 0, 0.00)"
                );
                System.out.println("✓ Admin user created (admin@greencart.com / admin123)");
            } else {
                System.out.println("✓ Admin user updated (admin@greencart.com / admin123)");
            }

            // Create or update delivery partner user
            int deliveryUpdated = jdbcTemplate.update(
                "UPDATE users SET password = ?, role = ? WHERE email = ?",
                "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy", // password: admin123
                "DELIVERY",
                "delivery@greencart.com"
            );
            
            if (deliveryUpdated == 0) {
                jdbcTemplate.execute(
                    "INSERT INTO users (email, password, role, eco_points, total_carbon_saved) " +
                    "VALUES ('delivery@greencart.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'DELIVERY', 0, 0.00)"
                );
                System.out.println("✓ Delivery partner user created (delivery@greencart.com / admin123)");
            } else {
                System.out.println("✓ Delivery partner user updated (delivery@greencart.com / admin123)");
            }

            System.out.println("Database initialization completed successfully!");
            
        } catch (Exception e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
