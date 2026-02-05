package com.greencart.repository;

import com.greencart.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbc;
    private final RowMapper<User> mapper = (rs, rowNum) -> {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setRole(rs.getString("role"));
        return u;
    };

    public UserRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public int save(User user) {
        return jdbc.update("INSERT INTO users(email,password,role) VALUES (?, ?, ?)",
                user.getEmail(), user.getPassword(), user.getRole());
    }

    public User findByEmail(String email) {
        List<User> users = jdbc.query("SELECT id, email, password, role, eco_points, total_carbon_saved FROM users WHERE email = ?", 
                (rs, rowNum) -> {
                    User u = new User();
                    u.setId(rs.getLong("id"));
                    u.setEmail(rs.getString("email"));
                    u.setPassword(rs.getString("password"));
                    u.setRole(rs.getString("role"));
                    u.setEcoPoints(rs.getInt("eco_points"));
                    u.setTotalCarbonSaved(rs.getBigDecimal("total_carbon_saved"));
                    return u;
                }, email);
        return users.isEmpty() ? null : users.get(0);
    }

    public List<User> findAll() {
        return jdbc.query("SELECT id, email, password, role FROM users", mapper);
    }

    public int update(User user) {
        return jdbc.update("UPDATE users SET email = ?, password = ?, role = ?, eco_points = ?, total_carbon_saved = ? WHERE id = ?",
                user.getEmail(), user.getPassword(), user.getRole(), user.getEcoPoints(), user.getTotalCarbonSaved(), user.getId());
    }

    public int updatePassword(String email, String newPassword) {
        return jdbc.update("UPDATE users SET password = ? WHERE email = ?", newPassword, email);
    }
}
