package com.greencart.repository;

import com.greencart.model.CartItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class CartRepository {
    private final JdbcTemplate jdbc;
    
    private final RowMapper<CartItem> mapper = (rs, rowNum) -> {
        CartItem item = new CartItem();
        item.setId(rs.getLong("id"));
        item.setBuyerId(rs.getLong("buyer_id"));
        item.setProductId(rs.getLong("product_id"));
        item.setQuantity(rs.getInt("quantity"));
        
        // Also fetch product details for display
        item.setProductName(rs.getString("name"));
        item.setProductPrice(rs.getBigDecimal("price"));
        item.setProductTags(rs.getString("tags"));
        item.setProductLocation(rs.getString("location"));
        return item;
    };

    public CartRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<CartItem> findByBuyerId(Long buyerId) {
        String sql = "SELECT c.id, c.buyer_id, c.product_id, c.quantity, " +
                     "p.name, p.price, p.tags, p.location " +
                     "FROM cart_items c JOIN products p ON c.product_id = p.id " +
                     "WHERE c.buyer_id = ?";
        return jdbc.query(sql, mapper, buyerId);
    }

    public int addItem(Long buyerId, Long productId, int quantity) {
        // Check if item already exists
        String checkSql = "SELECT COUNT(*) FROM cart_items WHERE buyer_id = ? AND product_id = ?";
        Integer count = jdbc.queryForObject(checkSql, Integer.class, buyerId, productId);
        
        if (count != null && count > 0) {
            // Update quantity
            return jdbc.update("UPDATE cart_items SET quantity = quantity + ? WHERE buyer_id = ? AND product_id = ?",
                    quantity, buyerId, productId);
        } else {
            // Insert new
            return jdbc.update("INSERT INTO cart_items(buyer_id, product_id, quantity) VALUES (?,?,?)",
                    buyerId, productId, quantity);
        }
    }

    public int deleteItem(Long buyerId, Long cartItemId) {
        return jdbc.update("DELETE FROM cart_items WHERE id = ? AND buyer_id = ?", cartItemId, buyerId);
    }

    public int clearCart(Long buyerId) {
        return jdbc.update("DELETE FROM cart_items WHERE buyer_id = ?", buyerId);
    }
}
