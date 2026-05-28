package com.app.usermanagement.service;

import com.app.usermanagement.entity.Staff;
import com.app.usermanagement.entity.User;
import com.app.usermanagement.entity.UserRole;
import com.app.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public CustomUserDetailsService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        System.out.println("=== CustomUserDetailsService.loadUserByUsername ===");
        System.out.println("Looking for user with email: " + email);

        Optional<com.app.usermanagement.entity.User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            System.out.println("❌ User not found with email: " + email);
            throw new UsernameNotFoundException("User not found with email: " + email);
        }

        com.app.usermanagement.entity.User user = userOptional.get();
        System.out.println("✅ User found: " + user.getEmail());
        System.out.println("📝 User details:");
        System.out.println("   - ID: " + user.getUserId());
        System.out.println("   - Name: " + user.getName());
        System.out.println("   - Role: " + user.getRole());
        System.out.println("   - Active: " + user.isActive());
        System.out.println("   - Password (hash): " + user.getPassword());

        // Check if user is active
        if (!user.isActive()) {
            System.out.println("❌ User account is deactivated");
            throw new UsernameNotFoundException("User account is deactivated");
        }

        // Create authorities based on user role
        List<GrantedAuthority> authorities = new ArrayList<>();
        String roleAuthority = "ROLE_" + user.getRole().name();
        authorities.add(new SimpleGrantedAuthority(roleAuthority));
        System.out.println("🎫 Added authority: " + roleAuthority);

        // If it's staff, add staff role as well
        if (user.getRole() == UserRole.STAFF && user instanceof Staff) {
            Staff staff = (Staff) user;
            String staffRoleAuthority = "ROLE_" + staff.getStaffRole().name();
            authorities.add(new SimpleGrantedAuthority(staffRoleAuthority));
            System.out.println("🎫 Added staff authority: " + staffRoleAuthority);
        }

        System.out.println("🏁 Returning UserDetails with " + authorities.size() + " authorities");

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                authorities
        );
    }
}