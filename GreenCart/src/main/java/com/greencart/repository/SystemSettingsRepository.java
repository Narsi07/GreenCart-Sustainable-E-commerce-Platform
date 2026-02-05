package com.greencart.repository;

import com.greencart.model.SystemSettings;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class SystemSettingsRepository {
    
    private final JdbcTemplate jdbc;

    public SystemSettingsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<SystemSettings> settingsMapper = (rs, rowNum) -> {
        SystemSettings settings = new SystemSettings();
        settings.setId(rs.getLong("id"));
        settings.setSettingKey(rs.getString("setting_key"));
        settings.setSettingValue(rs.getString("setting_value"));
        settings.setDescription(rs.getString("description"));
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            settings.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return settings;
    };

    // Get setting by key
    public SystemSettings findByKey(String key) {
        String sql = "SELECT * FROM system_settings WHERE setting_key = ?";
        List<SystemSettings> results = jdbc.query(sql, settingsMapper, key);
        return results.isEmpty() ? null : results.get(0);
    }

    // Get all settings
    public List<SystemSettings> findAll() {
        String sql = "SELECT * FROM system_settings ORDER BY setting_key";
        return jdbc.query(sql, settingsMapper);
    }

    // Update setting value
    public void updateValue(String key, String value) {
        String sql = "UPDATE system_settings SET setting_value = ?, updated_at = CURRENT_TIMESTAMP WHERE setting_key = ?";
        jdbc.update(sql, value, key);
    }

    // Helper methods to get specific settings
    public BigDecimal getContributionPercentage() {
        SystemSettings setting = findByKey("contribution_percentage");
        return setting != null ? new BigDecimal(setting.getSettingValue()) : BigDecimal.ONE;
    }

    public int getEcoPointRedemptionRate() {
        SystemSettings setting = findByKey("eco_point_redemption_rate");
        return setting != null ? Integer.parseInt(setting.getSettingValue()) : 100;
    }

    // Helper method to calculate dollar value from points
    public BigDecimal pointsToDollars(int points) {
        int rate = getEcoPointRedemptionRate();
        return BigDecimal.valueOf(points).divide(BigDecimal.valueOf(rate), 2, BigDecimal.ROUND_DOWN);
    }

    // Helper method to calculate points from dollars
    public int dollarsToPoints(BigDecimal dollars) {
        int rate = getEcoPointRedemptionRate();
        return dollars.multiply(BigDecimal.valueOf(rate)).intValue();
    }
}
