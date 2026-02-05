package com.greencart.repository;

import com.greencart.model.DeliveryRun;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class DeliveryRunRepository {
    private final JdbcTemplate jdbc;

    public DeliveryRunRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Long createDeliveryRun(DeliveryRun run) {
        String sql = "INSERT INTO delivery_runs(pickup_point_location, status, total_distance, estimated_carbon, scheduled_time) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, run.getPickupPointLocation());
            ps.setString(2, run.getStatus());
            ps.setBigDecimal(3, run.getTotalDistance());
            ps.setBigDecimal(4, run.getEstimatedCarbon());
            ps.setObject(5, run.getScheduledTime());
            return ps;
        }, keyHolder);
        
        return keyHolder.getKey().longValue();
    }

    public void addOrderToRun(Long runId, Long orderId) {
        String sql = "UPDATE orders SET delivery_run_id = ? WHERE id = ?";
        jdbc.update(sql, runId, orderId);
    }

    public List<DeliveryRun> findPendingRuns() {
        String sql = "SELECT * FROM delivery_runs WHERE status = 'PENDING' ORDER BY scheduled_time";
        return jdbc.query(sql, (rs, rowNum) -> {
            DeliveryRun run = new DeliveryRun();
            run.setId(rs.getLong("id"));
            run.setPickupPointLocation(rs.getString("pickup_point_location"));
            run.setStatus(rs.getString("status"));
            run.setTotalDistance(rs.getBigDecimal("total_distance"));
            run.setEstimatedCarbon(rs.getBigDecimal("estimated_carbon"));
            run.setScheduledTime(rs.getTimestamp("scheduled_time").toLocalDateTime());
            run.setDeliveryPartnerId(rs.getObject("delivery_partner_id") != null ? rs.getLong("delivery_partner_id") : null);
            return run;
        });
    }

    public List<Long> findOrdersByRunId(Long runId) {
        String sql = "SELECT id FROM orders WHERE delivery_run_id = ?";
        return jdbc.query(sql, (rs, rowNum) -> rs.getLong("id"), runId);
    }

    public void assignPartnerToRun(Long runId, Long partnerId) {
        String sql = "UPDATE delivery_runs SET delivery_partner_id = ?, status = 'ASSIGNED' WHERE id = ?";
        jdbc.update(sql, partnerId, runId);
    }

    public List<DeliveryRun> findByPartnerId(Long partnerId) {
        String sql = "SELECT * FROM delivery_runs WHERE delivery_partner_id = ? ORDER BY scheduled_time DESC";
        return jdbc.query(sql, (rs, rowNum) -> {
            DeliveryRun run = new DeliveryRun();
            run.setId(rs.getLong("id"));
            run.setPickupPointLocation(rs.getString("pickup_point_location"));
            run.setStatus(rs.getString("status"));
            run.setTotalDistance(rs.getBigDecimal("total_distance"));
            run.setEstimatedCarbon(rs.getBigDecimal("estimated_carbon"));
            run.setScheduledTime(rs.getTimestamp("scheduled_time").toLocalDateTime());
            run.setDeliveryPartnerId(rs.getLong("delivery_partner_id"));
            return run;
        }, partnerId);
    }
}
