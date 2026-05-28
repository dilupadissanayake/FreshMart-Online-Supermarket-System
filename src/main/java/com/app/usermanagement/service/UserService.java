package com.app.usermanagement.service;

import com.app.usermanagement.entity.*;
import com.app.usermanagement.repository.UserRepository;
import com.app.usermanagement.repository.CustomerRepository;
import com.app.usermanagement.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Customer Registration
    public Customer registerCustomer(Customer customer) {
        if (userRepository.existsByEmail(customer.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        customer.setPassword(passwordEncoder.encode(customer.getPassword()));
        customer.setRole(UserRole.CUSTOMER);
        return customerRepository.save(customer);
    }

    // Create Staff (Admin only)
    public Staff createStaff(Staff staff) {
        if (userRepository.existsByEmail(staff.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        staff.setPassword(passwordEncoder.encode(staff.getPassword()));
        staff.setRole(UserRole.STAFF);
        return staffRepository.save(staff);
    }

    // Find user by email
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // Get all customers
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // Get all staff
    public List<Staff> getAllStaff() {
        return staffRepository.findAll();
    }

    // Get staff by role
    public List<Staff> getStaffByRole(StaffRole staffRole) {
        return staffRepository.findByStaffRole(staffRole);
    }

    // Update user
    public User updateUser(User user) {
        return userRepository.save(user);
    }

    // delete method
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(userId);
    }


    // Get user by ID
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
    }

    // Update user profile
    public User updateUserProfile(Long userId, User updatedUser) {
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        existingUser.setName(updatedUser.getName());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setPhone(updatedUser.getPhone());
        existingUser.setAddress(updatedUser.getAddress());

        return userRepository.save(existingUser);
    }

    // Update customer profile
    public Customer updateCustomerProfile(Long customerId, Customer updatedCustomer) {
        Customer existingCustomer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Check if email is being changed and if it's already taken by another user
        if (!existingCustomer.getEmail().equals(updatedCustomer.getEmail()) &&
                userRepository.existsByEmail(updatedCustomer.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        existingCustomer.setName(updatedCustomer.getName());
        existingCustomer.setEmail(updatedCustomer.getEmail());
        existingCustomer.setPhone(updatedCustomer.getPhone());
        existingCustomer.setAddress(updatedCustomer.getAddress());

        return customerRepository.save(existingCustomer);
    }

    // Update staff profile
    public Staff updateStaffProfile(Long staffId, Staff updatedStaff) {
        Staff existingStaff = staffRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff not found"));

        existingStaff.setName(updatedStaff.getName());
        existingStaff.setEmail(updatedStaff.getEmail());
        existingStaff.setPhone(updatedStaff.getPhone());
        existingStaff.setAddress(updatedStaff.getAddress());
        existingStaff.setDepartment(updatedStaff.getDepartment());
        existingStaff.setStaffRole(updatedStaff.getStaffRole());

        return staffRepository.save(existingStaff);
    }

    // Get customer by ID
    public Customer getCustomerById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    // Get staff by ID
    public Staff getStaffById(Long staffId) {
        return staffRepository.findById(staffId)
                .orElseThrow(() -> new RuntimeException("Staff not found"));
    }

    // Simple password reset (admin function)
    public void resetUserPassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // Change password (for logged-in users)
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify current password
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        // Update to new password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // Simple in-memory storage for reset codes (use Redis in production)
    private final Map<String, String> resetCodes = new ConcurrentHashMap<>();

    // Generate reset code
    public String generateResetCode(String email) {
        // Generate a simple 6-digit code
        String resetCode = String.format("%06d", new java.util.Random().nextInt(999999));
        resetCodes.put(email, resetCode);

        // Remove the code after 10 minutes
        new java.util.Timer().schedule(
                new java.util.TimerTask() {
                    @Override
                    public void run() {
                        resetCodes.remove(email);
                    }
                },
                10 * 60 * 1000 // 10 minutes
        );

        return resetCode;
    }

    // Verify reset code
    public boolean verifyResetCode(String email, String code) {
        String storedCode = resetCodes.get(email);
        return storedCode != null && storedCode.equals(code);
    }

    // Reset password by email (simple version)
    public void resetUserPasswordByEmail(String email, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Remove used code
        resetCodes.remove(email);
    }


}