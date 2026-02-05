-- Table for Community Goals (SDG Goals)
CREATE TABLE IF NOT EXISTS community_goals (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    sdg_number INTEGER NOT NULL,
    sdg_name VARCHAR(255) NOT NULL,
    description TEXT,
    target_amount DECIMAL(10, 2) NOT NULL,
    current_amount DECIMAL(10, 2) DEFAULT 0.00,
    status VARCHAR(20) DEFAULT 'INACTIVE', -- INACTIVE, ACTIVE, COMPLETED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

-- Table for System Settings
CREATE TABLE IF NOT EXISTS system_settings (
    id BIGSERIAL PRIMARY KEY,
    setting_key VARCHAR(100) UNIQUE NOT NULL,
    setting_value VARCHAR(255) NOT NULL,
    description TEXT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default settings
INSERT INTO system_settings (setting_key, setting_value, description) 
VALUES 
    ('contribution_percentage', '1.0', 'Percentage of each purchase contributed to active community goal'),
    ('eco_point_redemption_rate', '100', 'Number of eco points equal to $1.00')
ON CONFLICT (setting_key) DO NOTHING;

-- Add new columns to orders table for tracking contributions and redemptions
ALTER TABLE orders ADD COLUMN IF NOT EXISTS contribution_amount DECIMAL(10, 2) DEFAULT 0.00;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS points_redeemed INTEGER DEFAULT 0;
ALTER TABLE orders ADD COLUMN IF NOT EXISTS points_discount DECIMAL(10, 2) DEFAULT 0.00;
