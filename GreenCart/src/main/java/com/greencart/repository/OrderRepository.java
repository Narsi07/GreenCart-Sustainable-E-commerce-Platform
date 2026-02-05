package com.greencart.repository;

import com.greencart.model.Order;
import com.greencart.model.OrderItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class OrderRepository {
    private final JdbcTemplate jdbc;
    
    private final RowMapper<Order> orderMapper = (rs, rowNum) -> {
        Order order = new Order();
        order.setId(rs.getLong("id"));
        order.setBuyerId(rs.getLong("buyer_id"));
        order.setStatus(rs.getString("status"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setCarbonFootprint(rs.getBigDecimal("carbon_footprint"));
        order.setDeliveryMethod(rs.getString("delivery_method"));
        order.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        order.setBuyerAddress(rs.getString("buyer_address"));
        order.setSellerLocation(rs.getString("seller_location"));
        
        // New fields for community goals and points redemption
        order.setContributionAmount(rs.getBigDecimal("contribution_amount"));
        order.setPointsRedeemed(rs.getInt("points_redeemed"));
        order.setPointsDiscount(rs.getBigDecimal("points_discount"));
        
        // New fields for actual GPS tracking data
        order.setActualDistance(rs.getBigDecimal("actual_distance"));
        order.setActualCarbon(rs.getBigDecimal("actual_carbon"));
        
        Long partnerId = rs.getLong("delivery_partner_id");
        if (!rs.wasNull()) {
            order.setDeliveryPartnerId(partnerId);
        }
        Long runId = rs.getLong("delivery_run_id");
        if (!rs.wasNull()) {
            order.setDeliveryRunId(runId);
        }
        return order;
    };

    private final RowMapper<OrderItem> itemMapper = (rs, rowNum) -> {
        OrderItem item = new OrderItem();
        item.setId(rs.getLong("id"));
        item.setOrderId(rs.getLong("order_id"));
        item.setProductId(rs.getLong("product_id"));
        item.setProductName(rs.getString("product_name"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPrice(rs.getBigDecimal("price"));
        return item;
    };

    public OrderRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Long createOrder(Order order) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO orders(buyer_id, status, total_amount, carbon_footprint, delivery_method, buyer_address, seller_location, contribution_amount, points_redeemed, points_discount) VALUES (?,?,?,?,?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, order.getBuyerId());
            ps.setString(2, order.getStatus());
            ps.setBigDecimal(3, order.getTotalAmount());
            ps.setBigDecimal(4, order.getCarbonFootprint());
            ps.setString(5, order.getDeliveryMethod());
            ps.setString(6, order.getBuyerAddress());
            ps.setString(7, order.getSellerLocation());
            ps.setBigDecimal(8, order.getContributionAmount());
            ps.setInt(9, order.getPointsRedeemed());
            ps.setBigDecimal(10, order.getPointsDiscount());
            return ps;
        }, keyHolder);
        return ((Number) keyHolder.getKeys().get("id")).longValue();
    }

    public void addOrderItem(OrderItem item) {
        jdbc.update("INSERT INTO order_items(order_id, product_id, product_name, quantity, price) VALUES (?,?,?,?,?)",
                item.getOrderId(), item.getProductId(), item.getProductName(), item.getQuantity(), item.getPrice());
    }

    public List<Order> findByBuyerId(Long buyerId) {
        return jdbc.query("SELECT * FROM orders WHERE buyer_id = ? ORDER BY created_at DESC", orderMapper, buyerId);
    }

    public List<Order> findAvailableDeliveries() {
        return jdbc.query("SELECT * FROM orders WHERE status = 'AWAITING_PICKUP' AND delivery_partner_id IS NULL", 
                orderMapper);
    }

    public int claimDelivery(Long orderId, Long partnerId) {
        return jdbc.update("UPDATE orders SET delivery_partner_id = ?, status = 'OUT_FOR_DELIVERY' WHERE id = ? AND delivery_partner_id IS NULL",
                partnerId, orderId);
    }

    public List<OrderItem> findItemsByOrderId(Long orderId) {
        return jdbc.query("SELECT * FROM order_items WHERE order_id = ?", itemMapper, orderId);
    }

    public List<Order> findPendingCommunityPickups() {
        return jdbc.query(
            "SELECT * FROM orders WHERE delivery_method = 'COMMUNITY_PICKUP' AND status = 'AWAITING_PICKUP' AND delivery_run_id IS NULL ORDER BY created_at",
            orderMapper
        );
    }

    public Order findById(Long orderId) {
        List<Order> orders = jdbc.query("SELECT * FROM orders WHERE id = ?", 
            orderMapper,
            orderId
        );
        return orders.isEmpty() ? null : orders.get(0);
    }

    public void updateActualTrackingData(Long orderId, java.math.BigDecimal actualDistance, java.math.BigDecimal actualCarbon) {
        jdbc.update("UPDATE orders SET actual_distance = ?, actual_carbon = ? WHERE id = ?",
                actualDistance, actualCarbon, orderId);
    }
}
