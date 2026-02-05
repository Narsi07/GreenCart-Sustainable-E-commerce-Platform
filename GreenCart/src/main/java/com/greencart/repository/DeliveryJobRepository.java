package com.greencart.repository;

import com.greencart.model.DeliveryJob;
import com.greencart.model.DeliveryStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class DeliveryJobRepository {

    private final JdbcTemplate jdbcTemplate;

    public DeliveryJobRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<DeliveryJob> rowMapper = (rs, rowNum) -> {
        DeliveryJob job = new DeliveryJob();
        job.setId(rs.getLong("id"));
        job.setOrderId(rs.getLong("order_id"));
        job.setDeliveryPartnerId(rs.getLong("delivery_partner_id"));
        job.setDeliveryPartnerName(rs.getString("delivery_partner_name"));
        job.setPickupAddress(rs.getString("pickup_address"));
        job.setDeliveryAddress(rs.getString("delivery_address"));
        job.setStatus(DeliveryStatus.valueOf(rs.getString("status")));
        job.setEstimatedDistance(rs.getBigDecimal("estimated_distance"));
        job.setEstimatedCarbon(rs.getBigDecimal("estimated_carbon"));
        job.setActualDistance(rs.getBigDecimal("actual_distance"));
        job.setActualCarbon(rs.getBigDecimal("actual_carbon"));
        
        Timestamp assignedAt = rs.getTimestamp("assigned_at");
        if (assignedAt != null) job.setAssignedAt(assignedAt.toLocalDateTime());
        
        Timestamp startedAt = rs.getTimestamp("started_at");
        if (startedAt != null) job.setStartedAt(startedAt.toLocalDateTime());
        
        Timestamp completedAt = rs.getTimestamp("completed_at");
        if (completedAt != null) job.setCompletedAt(completedAt.toLocalDateTime());
        
        job.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return job;
    };

    public DeliveryJob create(DeliveryJob job) {
        String sql = "INSERT INTO delivery_jobs (order_id, delivery_partner_id, delivery_partner_name, " +
                    "pickup_address, delivery_address, status, estimated_distance, estimated_carbon, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, job.getOrderId());
            ps.setLong(2, job.getDeliveryPartnerId());
            ps.setString(3, job.getDeliveryPartnerName());
            ps.setString(4, job.getPickupAddress());
            ps.setString(5, job.getDeliveryAddress());
            ps.setString(6, job.getStatus().name());
            ps.setBigDecimal(7, job.getEstimatedDistance());
            ps.setBigDecimal(8, job.getEstimatedCarbon());
            ps.setTimestamp(9, Timestamp.valueOf(job.getCreatedAt()));
            return ps;
        }, keyHolder);
        
        // Get the ID from the key holder
        Number key = keyHolder.getKey();
        job.setId(key != null ? key.longValue() : null);
        return job;
    }

    public DeliveryJob findById(Long id) {
        String sql = "SELECT * FROM delivery_jobs WHERE id = ?";
        List<DeliveryJob> jobs = jdbcTemplate.query(sql, rowMapper, id);
        return jobs.isEmpty() ? null : jobs.get(0);
    }

    public List<DeliveryJob> findByDeliveryPartnerId(Long partnerId) {
        String sql = "SELECT * FROM delivery_jobs WHERE delivery_partner_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, rowMapper, partnerId);
    }

    public List<DeliveryJob> findActiveByDeliveryPartnerId(Long partnerId) {
        String sql = "SELECT * FROM delivery_jobs WHERE delivery_partner_id = ? AND status = 'ACTIVE'";
        return jdbcTemplate.query(sql, rowMapper, partnerId);
    }

    public DeliveryJob findByOrderId(Long orderId) {
        String sql = "SELECT * FROM delivery_jobs WHERE order_id = ?";
        List<DeliveryJob> jobs = jdbcTemplate.query(sql, rowMapper, orderId);
        return jobs.isEmpty() ? null : jobs.get(0);
    }

    public List<DeliveryJob> findAll() {
        String sql = "SELECT * FROM delivery_jobs ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public void updateStatus(Long jobId, DeliveryStatus status) {
        String sql = "UPDATE delivery_jobs SET status = ? WHERE id = ?";
        jdbcTemplate.update(sql, status.name(), jobId);
    }

    public void startJob(Long jobId) {
        String sql = "UPDATE delivery_jobs SET status = 'ACTIVE', started_at = ? WHERE id = ?";
        jdbcTemplate.update(sql, Timestamp.valueOf(java.time.LocalDateTime.now()), jobId);
    }

    public void completeJob(Long jobId, BigDecimal actualDistance, BigDecimal actualCarbon) {
        String sql = "UPDATE delivery_jobs SET status = 'COMPLETED', actual_distance = ?, " +
                    "actual_carbon = ?, completed_at = ? WHERE id = ?";
        jdbcTemplate.update(sql, actualDistance, actualCarbon, 
                          Timestamp.valueOf(java.time.LocalDateTime.now()), jobId);
    }

    public void updateActualData(Long jobId, BigDecimal actualDistance, BigDecimal actualCarbon) {
        String sql = "UPDATE delivery_jobs SET actual_distance = ?, actual_carbon = ? WHERE id = ?";
        jdbcTemplate.update(sql, actualDistance, actualCarbon, jobId);
    }
}
