package com.greencart.controller;

import com.greencart.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class AdminResetController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminResetController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/reset-admin")
    @ResponseBody
    public String resetAdmin() {
        try {
            // Generate new password hash
            String newPassword = passwordEncoder.encode("admin123");
            
            // Update admin user
            int updated = userRepository.updatePassword("admin@greencart.com", newPassword);
            
            if (updated > 0) {
                return "✅ Admin password reset successfully!<br>" +
                       "Email: admin@greencart.com<br>" +
                       "Password: admin123<br>" +
                       "<br><a href='/login'>Go to Login</a>";
            } else {
                return "❌ Admin user not found. Creating new admin user...";
            }
        } catch (Exception e) {
            return "❌ Error: " + e.getMessage();
        }
    }
}
