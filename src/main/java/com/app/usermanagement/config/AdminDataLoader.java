package com.app.usermanagement.config;

import com.app.usermanagement.entity.User;
import com.app.usermanagement.entity.UserRole;
import com.app.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminDataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        createAdminUser();
    }

    private void createAdminUser() {
        String adminEmail = "admin@gmail.com";

        // Check if admin already exists
        if (userRepository.findByEmail(adminEmail).isEmpty()) {
            System.out.println("=== Creating Admin User ===");

            User admin = new User();
            admin.setName("System Administrator");
            admin.setEmail(adminEmail);
            admin.setPhone("0000000000");
            admin.setAddress("System Address");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(UserRole.ADMIN);
            admin.setActive(true);

            User savedAdmin = userRepository.save(admin);
            System.out.println("✅ Admin user created successfully!");
            System.out.println("📧 Email: " + adminEmail);
            System.out.println("🔑 Password: admin123");
            System.out.println("👤 Role: ADMIN");
            System.out.println("🆔 User ID: " + savedAdmin.getUserId());
            System.out.println("🔐 Password Hash: " + savedAdmin.getPassword());
        } else {
            System.out.println("ℹ️ Admin user already exists: " + adminEmail);

            // Verify the existing admin user
            userRepository.findByEmail(adminEmail).ifPresent(admin -> {
                System.out.println("Existing admin details:");
                System.out.println("   - ID: " + admin.getUserId());
                System.out.println("   - Name: " + admin.getName());
                System.out.println("   - Role: " + admin.getRole());
                System.out.println("   - Active: " + admin.isActive());

                // Test password
                boolean passwordMatches = passwordEncoder.matches("admin123", admin.getPassword());
                System.out.println("   - Password 'admin123' matches: " + passwordMatches);
            });
        }
    }
}