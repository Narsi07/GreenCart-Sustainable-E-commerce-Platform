package com.greencart.repository;

import com.greencart.model.CommunityGoal;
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
public class CommunityGoalRepository {
    
    private final JdbcTemplate jdbc;

    public CommunityGoalRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<CommunityGoal> goalMapper = (rs, rowNum) -> {
        CommunityGoal goal = new CommunityGoal();
        goal.setId(rs.getLong("id"));
        goal.setTitle(rs.getString("title"));
        goal.setSdgNumber(rs.getInt("sdg_number"));
        goal.setSdgName(rs.getString("sdg_name"));
        goal.setDescription(rs.getString("description"));
        goal.setTargetAmount(rs.getBigDecimal("target_amount"));
        goal.setCurrentAmount(rs.getBigDecimal("current_amount"));
        goal.setStatus(rs.getString("status"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            goal.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp completedAt = rs.getTimestamp("completed_at");
        if (completedAt != null) {
            goal.setCompletedAt(completedAt.toLocalDateTime());
        }
        
        return goal;
    };

    // Create a new community goal
    public Long create(CommunityGoal goal) {
        String sql = "INSERT INTO community_goals(title, sdg_number, sdg_name, description, target_amount, current_amount, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, goal.getTitle());
            ps.setInt(2, goal.getSdgNumber());
            ps.setString(3, goal.getSdgName());
            ps.setString(4, goal.getDescription());
            ps.setBigDecimal(5, goal.getTargetAmount());
            ps.setBigDecimal(6, goal.getCurrentAmount() != null ? goal.getCurrentAmount() : BigDecimal.ZERO);
            ps.setString(7, goal.getStatus() != null ? goal.getStatus() : "INACTIVE");
            return ps;
        }, keyHolder);
        
        return ((Number) keyHolder.getKeys().get("id")).longValue();
    }

    // Get all community goals
    public List<CommunityGoal> findAll() {
        String sql = "SELECT * FROM community_goals ORDER BY created_at DESC";
        return jdbc.query(sql, goalMapper);
    }

    // Get goal by ID
    public CommunityGoal findById(Long id) {
        String sql = "SELECT * FROM community_goals WHERE id = ?";
        List<CommunityGoal> results = jdbc.query(sql, goalMapper, id);
        return results.isEmpty() ? null : results.get(0);
    }

    // Get the active goal
    public CommunityGoal findActiveGoal() {
        String sql = "SELECT * FROM community_goals WHERE status = 'ACTIVE' LIMIT 1";
        List<CommunityGoal> results = jdbc.query(sql, goalMapper);
        return results.isEmpty() ? null : results.get(0);
    }

    // Activate a goal (and deactivate others)
    public void activateGoal(Long goalId) {
        // First, deactivate all goals
        jdbc.update("UPDATE community_goals SET status = 'INACTIVE' WHERE status = 'ACTIVE'");
        
        // Then activate the selected goal
        jdbc.update("UPDATE community_goals SET status = 'ACTIVE' WHERE id = ?", goalId);
    }

    // Add contribution to active goal
    public void addContribution(BigDecimal amount) {
        String sql = "UPDATE community_goals SET current_amount = current_amount + ? WHERE status = 'ACTIVE'";
        jdbc.update(sql, amount);
        
        // Check if goal is completed
        CommunityGoal activeGoal = findActiveGoal();
        if (activeGoal != null && activeGoal.getCurrentAmount().compareTo(activeGoal.getTargetAmount()) >= 0) {
            completeGoal(activeGoal.getId());
        }
    }

    // Complete a goal
    private void completeGoal(Long goalId) {
        String sql = "UPDATE community_goals SET status = 'COMPLETED', completed_at = CURRENT_TIMESTAMP WHERE id = ?";
        jdbc.update(sql, goalId);
    }

    // Update goal
    public void update(CommunityGoal goal) {
        String sql = "UPDATE community_goals SET title = ?, sdg_number = ?, sdg_name = ?, description = ?, " +
                     "target_amount = ?, current_amount = ?, status = ? WHERE id = ?";
        jdbc.update(sql, 
            goal.getTitle(),
            goal.getSdgNumber(),
            goal.getSdgName(),
            goal.getDescription(),
            goal.getTargetAmount(),
            goal.getCurrentAmount(),
            goal.getStatus(),
            goal.getId()
        );
    }

    // Delete goal
    public void delete(Long id) {
        jdbc.update("DELETE FROM community_goals WHERE id = ?", id);
    }
}
