package com.greencart.repository;

import com.greencart.model.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProductRepository {
    private final JdbcTemplate jdbc;
    private final RowMapper<Product> mapper = (rs, rowNum) -> {
        Product p = new Product();
        p.setId(rs.getLong("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setStock(rs.getInt("stock"));
        p.setTags(rs.getString("tags"));
        Long sellerId = rs.getLong("seller_id");
        if (!rs.wasNull()) {
            p.setSellerId(sellerId);
        }
        p.setLocation(rs.getString("location"));
        return p;
    };

    public ProductRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public int save(Product p) {
        return jdbc.update("INSERT INTO products(name,description,price,stock,tags,seller_id,location) VALUES (?,?,?,?,?,?,?)",
                p.getName(), p.getDescription(), p.getPrice(), p.getStock(), p.getTags(), p.getSellerId(), p.getLocation());
    }

    public List<Product> findAll() {
        return jdbc.query("SELECT id,name,description,price,stock,tags,seller_id,location FROM products", mapper);
    }

    public Product findById(Long id) {
        List<Product> results = jdbc.query("SELECT id,name,description,price,stock,tags,seller_id,location FROM products WHERE id = ?", mapper, id);
        return results.isEmpty() ? null : results.get(0);
    }

    public List<Product> findBySellerId(Long sellerId) {
        return jdbc.query("SELECT id,name,description,price,stock,tags,seller_id,location FROM products WHERE seller_id = ?", mapper, sellerId);
    }

    public int update(Product p) {
        return jdbc.update("UPDATE products SET name=?, description=?, price=?, stock=?, tags=?, location=? WHERE id=?",
                p.getName(), p.getDescription(), p.getPrice(), p.getStock(), p.getTags(), p.getLocation(), p.getId());
    }

    public int deleteById(Long id) {
        return jdbc.update("DELETE FROM products WHERE id = ?", id);
    }
}
