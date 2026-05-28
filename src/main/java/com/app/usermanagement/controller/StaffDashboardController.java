package com.app.usermanagement.controller;

import com.app.usermanagement.entity.Product;
import com.app.usermanagement.entity.Category;
import com.app.usermanagement.repository.ProductRepository;
import com.app.usermanagement.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class StaffDashboardController {

    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping("/staff/dashboard")
    public String showStaffDashboard(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        // Add staff-specific data to the model
        model.addAttribute("username", authentication.getName());
        model.addAttribute("role", authentication.getAuthorities());
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("lowStockProducts", productRepository.findLowStock());

        return "staff/dashboard";
    }

    @GetMapping("/staff/inventory")
    public String manageInventory(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("lowStockProducts", productRepository.findLowStock());
        return "staff/inventory";
    }

    @PostMapping("/staff/inventory/update-stock/{id}")
    public String updateStock(@PathVariable Long id, @RequestParam Integer newQuantity, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            product.setQuantity(newQuantity);
            productRepository.save(product);
        }

        return "redirect:/staff/inventory";
    }
}