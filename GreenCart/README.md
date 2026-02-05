# GreenCart — Hackathon scaffold

This repository contains a **complete Spring Boot + Thymeleaf + JDBC (JdbcTemplate)** scaffold for the GreenCart hackathon project implementing a sustainable e-commerce platform.

## Core technologies (all open source)
- **Spring Boot 3.1.6** (Web, Thymeleaf, JDBC, Security)
- **Thymeleaf** (server-side templates with `th:each`, `th:object`, etc.)
- **JdbcTemplate** (direct JDBC access via Spring)
- **H2 Database** (in-memory RDBMS for easy testing)
- **Bootstrap 5.3** (via CDN) for responsive UI
- **Maven Wrapper** included (no global Maven install needed!)

## Getting started

### Option 1: Using Maven Wrapper (recommended)
```powershell
.\mvnw.cmd spring-boot:run
```

### Option 2: Using Maven (if installed)
```powershell
mvn spring-boot:run
```

Then open your browser at **http://localhost:8080**

### H2 Database Console
Available at **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:mem:greencart`
- Username: `sa`
- Password: (leave blank)

## Implemented Features

### ✅ Epic 1: User & Role Management
- User registration with role selection (Buyer, Seller, Delivery Partner)
- Pre-provisioned Admin account (email: `admin@greencart.local`, password: `adminpass`)
- Pre-provisioned Seller account (email: `seller@greencart.local`, password: `sellerpass`)

### ✅ Epic 2: Product Catalog & E-Commerce
- **Product CRUD** (Sellers can create, edit, delete products)
- **Catalog browsing** with sustainability tags and location
- **Shopping Cart** (add to cart, view cart, remove items)
- **Checkout flow** with delivery method selection
- **Order tracking** (view order history with status)

### ✅ Epic 3: Logistics & Carbon Tracking
- **Carbon Footprint Calculator** - estimates CO₂ based on:
  - Delivery distance (mock estimation)
  - Product sustainability tags (Local, Organic, etc.)
- **Eco-Points system** - buyers earn points for low-carbon orders
- **Delivery Partner jobs** - view and claim available delivery orders
- **Community Pickup option** at checkout

### ✅ Epic 4: Novel Features
- **Seller Dashboard** - manage inventory, view products
- **Buyer Dashboard** - order history with carbon footprint tracking
- **Carbon Footprint Display** - shown in cart before checkout
- **Gamification** - Eco-Points calculation (10 points per kg CO₂ saved)
- **Dynamic Eco-Pricing** - infrastructure ready for local discounts

## Project Structure

```
src/main/java/com/greencart/
├── GreenCartApplication.java          # Spring Boot main class
├── config/
│   └── SecurityConfig.java            # Security configuration (permits all for demo)
├── controller/
│   ├── CartController.java            # Cart & Checkout
│   ├── DeliveryController.java        # Delivery Partner jobs
│   ├── ProductController.java         # Product catalog
│   ├── SellerController.java          # Seller CRUD dashboard
│   └── UserController.java            # User registration
├── model/
│   ├── CartItem.java
│   ├── Order.java
│   ├── OrderItem.java
│   ├── Product.java
│   └── User.java
├── repository/                         # JDBC repositories
│   ├── CartRepository.java
│   ├── OrderRepository.java
│   ├── ProductRepository.java
│   └── UserRepository.java
└── service/
    └── CarbonFootprintService.java    # Carbon calculation logic

src/main/resources/
├── application.properties              # H2 config
├── schema.sql                          # Database DDL
├── data.sql                            # Seed data
└── templates/                          # Thymeleaf views
    ├── fragments/header.html
    ├── cart.html
    ├── catalog.html
    ├── orders.html
    ├── register.html
    ├── delivery/jobs.html
    └── seller/
        ├── dashboard.html
        └── product-form.html
```

## Key Implementation Highlights

### MVC Architecture
- **Model**: POJOs (User, Product, Order, etc.)
- **View**: Thymeleaf templates using `th:each`, `th:object`, `th:field`
- **Controller**: Spring `@Controller` with `@GetMapping`/`@PostMapping`

### JDBC Usage
All repositories use `JdbcTemplate`:
```java
jdbc.update("INSERT INTO products(...) VALUES (?,?,?)", ...);
jdbc.query("SELECT * FROM products", rowMapper);
```

### Thymeleaf Features Demonstrated
- `th:each` for iteration (replaces JSP `<c:forEach>`)
- `th:object` and `th:field` for form binding
- `th:if` / `th:unless` for conditionals
- Fragment includes with `th:replace`

### Spring MVC Navigation
- Uses `@GetMapping` / `@PostMapping` (replaces JSF navigation)
- `redirect:/` for post-redirect-get pattern

## Next Steps (Optional Enhancements)

- [ ] Wire Spring Security with real login/sessions (currently permits all)
- [ ] Add Admin SDG Dashboard with platform-wide metrics
- [ ] Implement AI-based "Greener Alternative" recommender
- [ ] Add user profile page showing total carbon saved and badges
- [ ] Integrate Google Maps API for real distance calculation
- [ ] Add search & filter by tags/distance in catalog
- [ ] Deploy to cloud (Azure, AWS, or Heroku)

## Database Schema

### Tables
- `users` - User accounts with roles and eco-points
- `products` - Product catalog with sustainability tags
- `orders` - Order records with carbon footprint
- `order_items` - Line items for each order
- `cart_items` - Shopping cart items

## Contributing

This is a hackathon scaffold. Feel free to extend it with additional features from the product backlog!
