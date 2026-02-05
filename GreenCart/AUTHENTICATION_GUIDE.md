# 🔐 GreenCart Authentication Guide

## Overview
GreenCart now has a complete authentication system that requires users to login before performing most actions. Users can browse products as guests, but must login to add items to cart, checkout, or access seller/delivery features.

## Demo Accounts

All demo accounts use the password: **password123**

| Email | Password | Role | Access |
|-------|----------|------|--------|
| buyer@greencart.local | password123 | BUYER | Shopping, Cart, Checkout |
| seller@greencart.local | password123 | SELLER | Seller Dashboard, Product Management |
| admin@greencart.local | password123 | ADMIN | Full System Access |

## Access Control

### 🌍 Public Access (No Login Required)
- Home page (`/`)
- Product catalog browsing (`/products`)
- Registration page (`/register`)
- Login page (`/login`)
- Static resources (CSS, JS, images)

### 🔒 Protected Pages (Login Required)
- Shopping cart (`/cart`)
- Add to cart functionality
- Checkout process
- Order history (`/orders`)
- User profile

### 👔 Role-Based Access
- **SELLER Role**: Access to seller dashboard (`/seller/dashboard`)
- **DELIVERY Role**: Access to delivery jobs (`/delivery/jobs`)
- **BUYER Role**: Standard shopping features

## Features

### ✨ User Experience
1. **Guest Browsing**: Users can view all products without logging in
2. **Smart Redirects**: Attempting to access protected pages redirects to login
3. **Login Remember**: "Remember me" option available on login page
4. **Registration Success**: New users are redirected to login with success message
5. **Error Handling**: Clear error messages for invalid credentials

### 🔑 Security Features
1. **BCrypt Password Hashing**: All passwords hashed with BCrypt (10 rounds)
2. **Database Authentication**: User credentials stored and verified in H2 database
3. **Session Management**: Spring Security handles session state
4. **CSRF Protection**: Enabled by default for all POST requests
5. **Role-Based Authorization**: Fine-grained access control by user role

### 🎨 UI Enhancements
1. **Dynamic Navigation**: Login/logout buttons based on authentication state
2. **User Dropdown**: Shows logged-in user email in navigation
3. **Role-Specific Links**: Seller and Delivery links only visible to appropriate roles
4. **Modern Login Page**: Beautiful card-based design with gradient header

## How to Use

### For New Users
1. Navigate to `/register` or click "Register" in the navigation
2. Fill in email, password, and select role
3. Click "Register" button
4. You'll be redirected to login page with success message
5. Login with your credentials

### For Existing Users
1. Navigate to `/login` or click "Login" in the navigation
2. Enter your email and password
3. Optionally check "Remember me"
4. Click "Login" button
5. You'll be redirected to the products page

### Logout
1. Click on your email in the top-right dropdown
2. Click "🔒 Logout"
3. You'll be logged out and redirected to login page

## Technical Implementation

### Components

#### 1. SecurityConfig.java
- Configures Spring Security with form-based authentication
- Defines public vs. protected routes
- Sets up BCrypt password encoder
- Configures login/logout behavior

#### 2. CustomUserDetailsService.java
- Implements Spring Security's `UserDetailsService`
- Loads users from database by email
- Converts User model to Spring Security UserDetails
- Assigns role-based authorities (ROLE_BUYER, ROLE_SELLER, etc.)

#### 3. LoginController.java
- Handles login page display
- Shows error messages on failed login
- Shows success message after registration or logout

#### 4. login.html
- Beautiful login form template
- Displays error/success alerts
- Shows demo account credentials
- Links to registration and guest browsing

#### 5. UserController.java
- Enhanced registration with password hashing
- Email duplicate checking
- Redirects to login after successful registration

#### 6. header.html (fragments)
- Conditional navigation based on authentication status
- Uses Thymeleaf Security dialect (`sec:authorize`)
- Shows login/logout buttons appropriately
- Displays user email when authenticated

## Testing Authentication

### Test Scenario 1: Guest Access
1. Open browser to `http://localhost:8080`
2. Click "Products" - should work without login
3. Try clicking "Cart" - should redirect to login page

### Test Scenario 2: Login Flow
1. Navigate to `/login`
2. Enter: `buyer@greencart.local` / `password123`
3. Click Login
4. Should redirect to `/products` with full access to cart

### Test Scenario 3: Registration
1. Navigate to `/register`
2. Create new account
3. Should redirect to login with success message
4. Login with new credentials

### Test Scenario 4: Role-Based Access
1. Login as `seller@greencart.local` / `password123`
2. Navigation should show "Seller Dashboard" link
3. Click on seller dashboard - should have access
4. Logout and login as `buyer@greencart.local`
5. Seller Dashboard link should not be visible

### Test Scenario 5: Logout
1. Login with any account
2. Click on email dropdown in top-right
3. Click "Logout"
4. Should be logged out and redirected to login page

## Security Best Practices Implemented

✅ Passwords never stored in plaintext  
✅ BCrypt hashing with appropriate strength (10 rounds)  
✅ Authentication required for sensitive operations  
✅ Role-based access control for admin features  
✅ CSRF protection enabled  
✅ Session management by Spring Security  
✅ Secure password reset flow (future enhancement)  
✅ Input validation on registration  
✅ Email uniqueness enforced  

## Next Steps (Future Enhancements)

1. **Password Reset**: Add "Forgot Password" functionality
2. **Email Verification**: Send verification email on registration
3. **OAuth2 Integration**: Add social login (Google, GitHub)
4. **Two-Factor Authentication**: Add 2FA for enhanced security
5. **Account Lockout**: Lock account after multiple failed login attempts
6. **Session Timeout**: Configurable session timeout
7. **Password Strength Meter**: Visual feedback on password strength
8. **Activity Log**: Track user login/logout activities

## Troubleshooting

### Can't Login with Demo Accounts
- Ensure application is running
- Check database initialized correctly (check console logs)
- Verify BCrypt hashes in `data.sql`

### Redirected to Login Unexpectedly
- This is expected behavior for protected pages
- Login to gain access to cart, orders, etc.

### "Invalid email or password" Error
- Check email is correct (case-sensitive)
- Verify password is `password123` for demo accounts
- Ensure user exists in database

### Navigation Links Not Showing
- Ensure Thymeleaf Security extras dependency is present
- Check `xmlns:sec` namespace is declared in templates
- Verify user has appropriate role

## Files Modified for Authentication

```
src/main/java/com/greencart/
├── config/
│   └── SecurityConfig.java (NEW)
├── controller/
│   ├── LoginController.java (NEW)
│   └── UserController.java (ENHANCED)
├── repository/
│   └── UserRepository.java (ENHANCED)
└── service/
    └── CustomUserDetailsService.java (NEW)

src/main/resources/
├── data.sql (UPDATED with BCrypt hashes)
└── templates/
    ├── login.html (NEW)
    └── fragments/
        └── header.html (ENHANCED with sec:authorize)
```

---

**Built with Spring Security, BCrypt, and ❤️ for sustainable e-commerce**
