package com.app.usermanagement.controller;

import com.app.usermanagement.dto.CustomerRegistrationRequest;
import com.app.usermanagement.dto.ForgotPasswordRequest;
import com.app.usermanagement.dto.LoginRequest;
import com.app.usermanagement.entity.Customer;
import com.app.usermanagement.entity.User;
import com.app.usermanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    // Show login page
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "auth/login";
    }

    // Show customer registration page
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("customerRequest", new CustomerRegistrationRequest());
        return "auth/register";
    }

    // Process customer registration
    @PostMapping("/register")
    public String registerCustomer(
            @Valid @ModelAttribute("customerRequest") CustomerRegistrationRequest request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            Customer customer = new Customer(
                    request.getName(),
                    request.getEmail(),
                    request.getPhone(),
                    request.getAddress(),
                    request.getPassword()
            );

            userService.registerCustomer(customer);
            redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
            return "redirect:/login";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }



    @GetMapping("/forgot-password")
    public String showForgotPasswordForm(Model model) {
        model.addAttribute("forgotPasswordRequest", new ForgotPasswordRequest());
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(
            @Valid @ModelAttribute("forgotPasswordRequest") ForgotPasswordRequest request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "auth/forgot-password";
        }

        Optional<User> userOptional = userService.findByEmail(request.getEmail());

        if (userOptional.isPresent()) {
            // Generate a simple 6-digit code
            String resetCode = userService.generateResetCode(request.getEmail());
            redirectAttributes.addFlashAttribute("email", request.getEmail());
            redirectAttributes.addFlashAttribute("showResetForm", true);
            redirectAttributes.addFlashAttribute("success", "Reset code generated: " + resetCode);
        } else {
            redirectAttributes.addFlashAttribute("error", "Email not found");
        }

        return "redirect:/forgot-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestParam String email,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes) {

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match");
            redirectAttributes.addFlashAttribute("email", email);
            redirectAttributes.addFlashAttribute("showResetForm", true);
            return "redirect:/forgot-password";
        }

        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("error", "Password must be at least 6 characters");
            redirectAttributes.addFlashAttribute("email", email);
            redirectAttributes.addFlashAttribute("showResetForm", true);
            return "redirect:/forgot-password";
        }

        try {
            userService.resetUserPasswordByEmail(email, newPassword);
            redirectAttributes.addFlashAttribute("success", "Password reset successfully! Please login with your new password.");
            return "redirect:/login";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("email", email);
            redirectAttributes.addFlashAttribute("showResetForm", true);
            return "redirect:/forgot-password";
        }
    }
}