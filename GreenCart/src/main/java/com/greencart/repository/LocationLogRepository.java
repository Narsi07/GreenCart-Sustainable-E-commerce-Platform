package com.greencart.repository;

import com.greencart.model.LocationLog;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class LocationLogRepository {

    private final JdbcTemplate jdbcTemplate;

    public LocationLogRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<LocationLog> rowMapper = (rs, rowNum) -> {
        LocationLog log = new LocationLog();
        log.setId(rs.getLong("id"));
        log.setJobId(rs.getLong("job_id"));
        log.setLatitude(rs.getDouble("latitude"));
        log.setLongitude(rs.getDouble("longitude"));
        log.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
        return log;
    };

    public LocationLog save(LocationLog log) {
        String sql = "INSERT INTO location_logs (job_id, latitude, longitude, timestamp) VALUES (?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, log.getJobId());
            ps.setDouble(2, log.getLatitude());
            ps.setDouble(3, log.getLongitude());
            ps.setTimestamp(4, Timestamp.valueOf(log.getTimestamp()));
            return ps;
        }, keyHolder);
        
        log.setId(keyHolder.getKey().longValue());
        return log;
    }

    public List<LocationLog> findByJobId(Long jobId) {
        String sql = "SELECT * FROM location_logs WHERE job_id = ? ORDER BY timestamp ASC";
        return jdbcTemplate.query(sql, rowMapper, jobId);
    }

    public void deleteByJobId(Long jobId) {
        String sql = "DELETE FROM location_logs WHERE job_id = ?";
        jdbcTemplate.update(sql, jobId);
    }

    public int countByJobId(Long jobId) {
        String sql = "SELECT COUNT(*) FROM location_logs WHERE job_id = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, jobId);
    }
}
