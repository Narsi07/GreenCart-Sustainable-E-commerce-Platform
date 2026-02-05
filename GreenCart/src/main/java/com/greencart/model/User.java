package com.greencart.model;

import java.math.BigDecimal;

public class User {
    private Long id;
    private String email;
    private String password;
    private String role; // BUYER, SELLER, DELIVERY, ADMIN
    private Integer ecoPoints;
    private BigDecimal totalCarbonSaved;

    public User() {
        this.ecoPoints = 0;
        this.totalCarbonSaved = BigDecimal.ZERO;
    }

    public User(Long id, String email, String password, String role) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.role = role;
        this.ecoPoints = 0;
        this.totalCarbonSaved = BigDecimal.ZERO;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Integer getEcoPoints() { return ecoPoints; }
    public void setEcoPoints(Integer ecoPoints) { this.ecoPoints = ecoPoints; }

    public BigDecimal getTotalCarbonSaved() { return totalCarbonSaved; }
    public void setTotalCarbonSaved(BigDecimal totalCarbonSaved) { this.totalCarbonSaved = totalCarbonSaved; }
}
