package com.app.usermanagement.controller;

import com.app.usermanagement.entity.Customer;
import com.app.usermanagement.entity.Staff;
import com.app.usermanagement.entity.StaffRole;
import com.app.usermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminUserController {

    @Autowired
    private UserService userService;

    // === USER MANAGEMENT ===

    // Delete Customer (permanent delete)
    @PostMapping("/customers/delete/{id}")
    public String deleteCustomer(@PathVariable("id") Long customerId) {
        userService.deleteUser(customerId);
        return "redirect:/admin/dashboard?deleteSuccess=customer";
    }

    // Delete Staff (permanent delete)
    @PostMapping("/staff/delete/{id}")
    public String deleteStaff(@PathVariable("id") Long staffId) {
        userService.deleteUser(staffId);
        return "redirect:/admin/dashboard?deleteSuccess=staff";
    }

    // Show Edit Customer Form
    @GetMapping("/customers/edit/{id}")
    public String showEditCustomerForm(@PathVariable("id") Long customerId, Model model) {
        try {
            Customer customer = userService.getCustomerById(customerId);
            model.addAttribute("customer", customer);
            return "admin/edit-customer";
        } catch (RuntimeException e) {
            return "redirect:/admin/dashboard?error=customer_not_found";
        }
    }

    // Show Edit Staff Form
    @GetMapping("/staff/edit/{id}")
    public String showEditStaffForm(@PathVariable("id") Long staffId, Model model) {
        try {
            Staff staff = userService.getStaffById(staffId);
            model.addAttribute("staff", staff);
            model.addAttribute("staffRoles", StaffRole.values());
            return "admin/edit-staff";
        } catch (RuntimeException e) {
            return "redirect:/admin/dashboard?error=staff_not_found";
        }
    }

    // Update Customer
    @PostMapping("/customers/update/{id}")
    public String updateCustomer(@PathVariable("id") Long customerId,
                                 @ModelAttribute Customer customer,
                                 RedirectAttributes redirectAttributes) {
        try {
            userService.updateCustomerProfile(customerId, customer);
            redirectAttributes.addFlashAttribute("success", "Customer updated successfully");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    // Update Staff
    @PostMapping("/staff/update/{id}")
    public String updateStaff(@PathVariable("id") Long staffId,
                              @ModelAttribute Staff staff,
                              RedirectAttributes redirectAttributes) {
        try {
            userService.updateStaffProfile(staffId, staff);
            redirectAttributes.addFlashAttribute("success", "Staff updated successfully");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    // === PASSWORD RESET (ADMIN ONLY) ===

    // Show reset password form (admin)
    @GetMapping("/users/reset-password/{id}")
    public String showResetPasswordForm(@PathVariable("id") Long userId, Model model) {
        try {
            var user = userService.getUserById(userId);
            model.addAttribute("user", user);
            return "admin/reset-password";
        } catch (RuntimeException e) {
            return "redirect:/admin/dashboard?error=user_not_found";
        }
    }

    // Process admin password reset
    @PostMapping("/users/reset-password/{id}")
    public String processResetPassword(
            @PathVariable("id") Long userId,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            RedirectAttributes redirectAttributes) {

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match");
            return "redirect:/admin/users/reset-password/" + userId;
        }

        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("error", "Password must be at least 6 characters");
            return "redirect:/admin/users/reset-password/" + userId;
        }

        try {
            userService.resetUserPassword(userId, newPassword);
            redirectAttributes.addFlashAttribute("success", "Password reset successfully");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/dashboard";
    }
}