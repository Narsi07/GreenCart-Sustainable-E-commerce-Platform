-- Create an admin user
-- Email: admin@greencart.com
-- Password: admin123
-- BCrypt hash for "admin123"
INSERT INTO users (email, password, role, eco_points, total_carbon_saved)
VALUES ('admin@greencart.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', 0, 0.00)
ON CONFLICT (email) DO NOTHING;
