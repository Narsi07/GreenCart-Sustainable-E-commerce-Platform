# GreenCart Usage Guide

## 🚀 Getting Started

### 1. Build the Project
```powershell
.\mvnw.cmd clean package -DskipTests
```

### 2. Run the Application
```powershell
.\mvnw.cmd spring-boot:run
```

The application will start on **http://localhost:8080**

### 3. Access Points

| Service | URL | Description |
|---------|-----|-------------|
| **Main App** | http://localhost:8080 | Product catalog homepage |
| **H2 Console** | http://localhost:8080/h2-console | Database management console |

#### H2 Console Connection Details:
- **JDBC URL**: `jdbc:h2:mem:greencart`
- **Username**: `sa`
- **Password**: *(leave empty)*

---

## 📋 Features & Endpoints

### 🛍️ **For Buyers**

#### 1. User Registration
- **URL**: http://localhost:8080/register
- **Method**: GET (form) / POST (submit)
- **What it does**: Register as a new buyer or seller

#### 2. Product Catalog
- **URL**: http://localhost:8080/ or http://localhost:8080/products
- **Features**:
  - Browse all available products
  - View product details (name, price, description, stock)
  - See sustainability tags (Organic, Local, Fair-Trade, etc.)
  - View seller location
  - Add products to cart

#### 3. Shopping Cart
- **URL**: http://localhost:8080/cart
- **Features**:
  - View all items in your cart
  - See carbon footprint estimate for your order
  - Calculate eco-points you'll earn
  - Choose delivery method:
    - **STANDARD**: Regular delivery
    - **COMMUNITY_PICKUP**: Sustainable pickup option (lower carbon)
  - Checkout to create an order

#### 4. Order History
- **URL**: http://localhost:8080/orders
- **Features**:
  - View all your past orders
  - See order status (AWAITING_PICKUP, OUT_FOR_DELIVERY, DELIVERED)
  - Track carbon footprint per order
  - View eco-points earned

---

### 🏪 **For Sellers**

#### Seller Dashboard
- **URL**: http://localhost:8080/seller
- **Features**:
  - View all your products
  - Add new products
  - Edit existing products
  - Delete products
  - Manage inventory

#### Add/Edit Product Form
- **URL**: http://localhost:8080/seller/products/new
- **Fields**:
  - **Name**: Product name
  - **Description**: Detailed description
  - **Price**: Product price (e.g., 299.00)
  - **Stock**: Available quantity
  - **Tags**: Sustainability tags (comma-separated)
    - Examples: `Organic,Local`, `Fair-Trade,Sustainable`, `Low-Packaging`
  - **Location**: Seller's location (e.g., "Bangalore", "Mumbai")

---

### 🚚 **For Delivery Partners**

#### Delivery Jobs Board
- **URL**: http://localhost:8080/delivery/jobs
- **Features**:
  - View available delivery jobs (orders awaiting pickup)
  - See order details (buyer, amount, carbon footprint)
  - Claim delivery jobs (assigns you as delivery partner)
  - Claimed orders move to "OUT_FOR_DELIVERY" status

---

## 🌍 Carbon Footprint & Eco-Points

### How Carbon Footprint is Calculated:
1. **Base calculation**: 0.15 kg CO2 per kilometer
2. **Distance estimation**:
   - Same city: ~5 km
   - Different cities: ~30 km
3. **Tag multipliers**:
   - `Local`: 0.5× (50% reduction)
   - `Sustainable` or `Organic`: 0.8× (20% reduction)
   - `Imported`: 1.5× (50% increase)

### Eco-Points System:
- **Threshold**: 3 kg CO2 (average order)
- **Formula**: If your order is below 3 kg:
  - Points = (3.0 - carbon_footprint) × 10
- **Example**: 
  - 1.5 kg order → (3.0 - 1.5) × 10 = **15 eco-points**
  - 2.7 kg order → (3.0 - 2.7) × 10 = **3 eco-points**

---

## 🧪 Testing the Application

### Pre-loaded Test Data:
The database comes with sample data:

**Users:**
- **Admin**: `admin@greencart.local` / `adminpass`
- **Seller**: `seller@greencart.local` / `sellerpass`

**Products:**
1. **Organic Vegetables** - ₹150.00
   - Tags: `Organic,Local`
   - Stock: 50 units
   
2. **Eco-Friendly Water Bottle** - ₹299.00
   - Tags: `Low-Packaging,Sustainable`
   - Stock: 100 units
   
3. **Fair Trade Coffee** - ₹450.00
   - Tags: `Fair-Trade,Imported`
   - Stock: 30 units

### Test Scenarios:

#### Scenario 1: Buyer Journey
1. Go to http://localhost:8080
2. Browse products
3. Click "Add to Cart" on 2-3 products
4. View cart at http://localhost:8080/cart
5. Observe carbon footprint calculation
6. Choose delivery method (try COMMUNITY_PICKUP for lower carbon)
7. Click "Checkout"
8. View your order at http://localhost:8080/orders

#### Scenario 2: Seller Journey
1. Go to http://localhost:8080/seller
2. Click "Add New Product"
3. Fill in product details with sustainability tags
4. Save product
5. Try editing the product
6. View product in buyer catalog

#### Scenario 3: Delivery Partner Journey
1. Complete Buyer Scenario 1 (create an order)
2. Go to http://localhost:8080/delivery/jobs
3. See your order in the list (status: AWAITING_PICKUP)
4. Click "Claim Delivery"
5. Refresh - order should disappear from available jobs

#### Scenario 4: Carbon Comparison
1. Add "Organic Vegetables" (Local tag) to cart
2. Add "Fair Trade Coffee" (Imported tag) to cart
3. View cart - compare carbon footprints
4. Notice Local products have lower carbon impact

---

## 🛠️ Development & Customization

### Project Structure:
```
src/main/java/com/greencart/
├── GreenCartApplication.java       # Main entry point
├── model/                          # Data models
│   ├── User.java
│   ├── Product.java
│   ├── Order.java
│   ├── OrderItem.java
│   └── CartItem.java
├── repository/                     # Database access
│   ├── UserRepository.java
│   ├── ProductRepository.java
│   ├── CartRepository.java
│   └── OrderRepository.java
├── controller/                     # HTTP endpoints
│   ├── UserController.java
│   ├── ProductController.java
│   ├── CartController.java
│   ├── SellerController.java
│   └── DeliveryController.java
├── service/                        # Business logic
│   └── CarbonFootprintService.java
└── config/
    └── SecurityConfig.java         # Security settings

src/main/resources/
├── templates/                      # Thymeleaf HTML templates
├── schema.sql                      # Database schema
├── data.sql                        # Seed data
└── application.properties          # Configuration
```

### Adding New Features:

#### Add New Product Tags:
1. Edit `ProductController.java` or `SellerController.java`
2. Modify form validation
3. Update `CarbonFootprintService.java` to add new tag multipliers

#### Change Carbon Calculation:
Edit `CarbonFootprintService.java`:
```java
private static final double BASE_CO2_PER_KM = 0.15; // Modify this value
```

#### Add Authentication:
Currently, the app uses mock user IDs:
- Buyer: `userId = 1L`
- Seller: `sellerId = 2L`
- Delivery Partner: `partnerId = 3L`

To add real login:
1. Enable Spring Security in `SecurityConfig.java`
2. Add login page template
3. Update controllers to use authenticated user from session

---

## 🎯 Hackathon Features Checklist

✅ **User & Role Management**
- [x] User registration
- [x] Role-based access (Buyer, Seller, Delivery, Admin)

✅ **E-Commerce Features**
- [x] Product catalog
- [x] Shopping cart
- [x] Order placement
- [x] Order tracking

✅ **Sustainability Features**
- [x] Carbon footprint calculator
- [x] Eco-points gamification
- [x] Sustainability tags
- [x] Local/community delivery options

✅ **Seller Features**
- [x] Product CRUD dashboard
- [x] Inventory management

✅ **Delivery Logistics**
- [x] Delivery job board
- [x] Partner assignment
- [x] Order status tracking

✅ **Technical Requirements**
- [x] Spring Boot + MVC
- [x] Thymeleaf templates
- [x] JDBC with JdbcTemplate
- [x] H2 in-memory database
- [x] Bootstrap UI
- [x] Maven build

---

## 🐛 Troubleshooting

### Port Already in Use:
If port 8080 is busy, change it in `application.properties`:
```properties
server.port=8081
```

### Database Not Initializing:
Check that `schema.sql` and `data.sql` exist in `src/main/resources/`

### Build Errors:
```powershell
# Clean rebuild
.\mvnw.cmd clean install -DskipTests
```

### Application Won't Start:
```powershell
# Check Java version (should be 17+)
java -version

# Verbose startup logs
.\mvnw.cmd spring-boot:run -X
```

---

## 📊 Database Schema

### Tables:
1. **users** - User accounts with roles and eco-points
2. **products** - Product catalog with sustainability data
3. **orders** - Order records with carbon tracking
4. **order_items** - Order line items
5. **cart_items** - Shopping cart contents

### View Database:
1. Start the app
2. Go to http://localhost:8080/h2-console
3. Connect with JDBC URL: `jdbc:h2:mem:greencart`
4. Run SQL queries to explore data

---

## 🎨 UI Customization

Templates use Bootstrap 5 CDN. To customize:

### Change Theme Colors:
Edit `src/main/resources/templates/fragments/header.html`:
```html
<!-- Replace Bootstrap CDN with custom theme -->
<link href="https://bootswatch.com/5/flatly/bootstrap.min.css" rel="stylesheet">
```

### Add Custom CSS:
Create `src/main/resources/static/css/custom.css` and link in header

---

## 📝 Next Steps / Enhancements

### Recommended Improvements:
1. **Authentication**:
   - Add login page
   - Session management
   - Password encryption with BCrypt

2. **Admin Dashboard**:
   - View all users
   - Manage products
   - Generate SDG reports

3. **Enhanced Carbon Tracking**:
   - Real-time carbon API integration
   - Shipping route optimization
   - Carbon offset suggestions

4. **Payment Integration**:
   - Add payment gateway (Razorpay/Stripe)
   - Order confirmation emails

5. **Product Search**:
   - Full-text search
   - Filter by tags/price/location
   - Sort options

6. **Reviews & Ratings**:
   - Product reviews
   - Seller ratings
   - Sustainability certifications

---

## 📞 Support

For issues or questions:
1. Check console logs in terminal
2. Inspect H2 database at `/h2-console`
3. Review Spring Boot error messages
4. Check `application.properties` configuration

---

## 🏆 Demo Script for Presentation

### 5-Minute Demo Flow:

**Minute 1**: Introduction
- "GreenCart is a sustainable e-commerce platform"
- Show homepage with products

**Minute 2**: Buyer Journey
- Add products to cart
- Show carbon footprint calculation
- Highlight eco-points

**Minute 3**: Sustainability Features
- Compare Local vs Imported products
- Explain tag-based carbon reduction
- Choose COMMUNITY_PICKUP delivery

**Minute 4**: Seller Dashboard
- Add new sustainable product
- Set location and tags
- Save and view in catalog

**Minute 5**: Delivery Logistics
- Show delivery jobs board
- Claim a delivery
- Track order status change

**Closing**: Highlight open-source stack and scalability

---

**Built with ❤️ for sustainability and powered by Spring Boot**
