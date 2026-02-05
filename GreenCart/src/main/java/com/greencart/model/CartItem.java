package com.greencart.model;

import java.math.BigDecimal;

public class CartItem {
    private Long id;
    private Long buyerId;
    private Long productId;
    private String productName;
    private BigDecimal productPrice;
    private Integer quantity;
    private String productTags;
    private String productLocation;

    public CartItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBuyerId() { return buyerId; }
    public void setBuyerId(Long buyerId) { this.buyerId = buyerId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public BigDecimal getProductPrice() { return productPrice; }
    public void setProductPrice(BigDecimal productPrice) { this.productPrice = productPrice; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getProductTags() { return productTags; }
    public void setProductTags(String productTags) { this.productTags = productTags; }

    public String getProductLocation() { return productLocation; }
    public void setProductLocation(String productLocation) { this.productLocation = productLocation; }

    public BigDecimal getSubtotal() {
        if (productPrice != null && quantity != null) {
            return productPrice.multiply(BigDecimal.valueOf(quantity));
        }
        return BigDecimal.ZERO;
    }
}
