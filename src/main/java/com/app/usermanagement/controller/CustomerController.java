package com.app.usermanagement.controller;

import com.app.usermanagement.entity.Customer;
import com.app.usermanagement.entity.User;
import com.app.usermanagement.entity.Product;
import com.app.usermanagement.entity.Category;
import com.app.usermanagement.entity.Order;
import com.app.usermanagement.entity.Feedback;
import com.app.usermanagement.service.UserService;
import com.app.usermanagement.service.FeedbackService;
import com.app.usermanagement.repository.ProductRepository;
import com.app.usermanagement.repository.CategoryRepository;
import com.app.usermanagement.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private FeedbackService feedbackService;

    @GetMapping("/dashboard")
    public String customerDashboard(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Optional<User> userOptional = userService.findByEmail(email);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            model.addAttribute("user", user);
            model.addAttribute("username", authentication.getName());
            model.addAttribute("featuredProducts", productRepository.findAll().stream().limit(6).toList());
            model.addAttribute("categories", categoryRepository.findAll());
            
            // Add recent orders
            List<Order> recentOrders = orderRepository.findByUserIdOrderByOrderDateDesc(user.getUserId()).stream().limit(5).toList();
            model.addAttribute("recentOrders", recentOrders);
            
            // Add recent feedback
            List<Feedback> recentFeedback = feedbackService.findByUserId(user.getUserId()).stream().limit(3).toList();
            model.addAttribute("recentFeedback", recentFeedback);
            
            return "customer/dashboard";
        } else {
            return "redirect:/login?error=user_not_found";
        }
    }

    @GetMapping("/profile")
    public String customerProfile(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        User user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        model.addAttribute("user", user);
        return "customer/profile";
    }

    @GetMapping("/profile/edit")
    public String editCustomerProfile(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        User user = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        // Create a customer object for the form
        Customer customer = new Customer();
        customer.setUserId(user.getUserId());
        customer.setName(user.getName());
        customer.setEmail(user.getEmail());
        customer.setPhone(user.getPhone());
        customer.setAddress(user.getAddress());

        model.addAttribute("customer", customer);
        return "customer/edit-profile";
    }

    @PostMapping("/profile/update")
    public String updateCustomerProfile(@Valid @ModelAttribute("customer") Customer customer,
                                        BindingResult result,
                                        Model model,
                                        RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("customer", customer);
            return "customer/edit-profile";
        }

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();

            // Get the current user to ensure we're updating the correct customer
            User currentUser = userService.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Update the customer profile
            Customer updatedCustomer = userService.updateCustomerProfile(currentUser.getUserId(), customer);

            redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
            return "redirect:/customer/profile";

        } catch (Exception e) {
            model.addAttribute("error", "Failed to update profile: " + e.getMessage());
            model.addAttribute("customer", customer);
            return "customer/edit-profile";
        }
    }


}