package com.app.usermanagement.controller;

import com.app.usermanagement.entity.Staff;
import com.app.usermanagement.entity.StaffRole;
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
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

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
    public String adminDashboard(Model model) {
        model.addAttribute("customers", userService.getAllCustomers());
        model.addAttribute("staff", userService.getAllStaff());
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("lowStockProducts", productRepository.findLowStock());
        
        // Add order statistics
        model.addAttribute("totalOrders", orderRepository.count());
        model.addAttribute("pendingOrders", orderRepository.countByStatus(Order.OrderStatus.PENDING));
        model.addAttribute("recentOrders", orderRepository.findAllByOrderByOrderDateDesc().stream().limit(5).toList());
        
        // Add feedback statistics
        model.addAttribute("totalFeedback", feedbackService.getTotalFeedbackCount());
        model.addAttribute("pendingFeedback", feedbackService.getPendingFeedbackCount());
        model.addAttribute("averageRating", feedbackService.getAverageRating());
        model.addAttribute("recentFeedback", feedbackService.getRecentFeedback(7).stream().limit(5).toList());
        
        return "admin/dashboard";
    }

    @GetMapping("/staff/create")
    public String showCreateStaffForm(Model model) {
        model.addAttribute("staff", new Staff());
        model.addAttribute("staffRoles", StaffRole.values());
        return "admin/create-staff";
    }

    @PostMapping("/staff/create")
    public String createStaff(@ModelAttribute Staff staff) {
        userService.createStaff(staff);
        return "redirect:/admin/dashboard";
    }
    
    // Product Management
    @GetMapping("/products")
    public String manageProducts(Model model) {
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/products";
    }
    
    @GetMapping("/products/create")
    public String showCreateProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/create-product";
    }
    
    @PostMapping("/products/create")
    public String createProduct(@ModelAttribute Product product) {
        productRepository.save(product);
        return "redirect:/admin/products";
    }
    
    @GetMapping("/products/edit/{id}")
    public String showEditProductForm(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return "redirect:/admin/products";
        }
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/edit-product";
    }
    
    @PostMapping("/products/edit/{id}")
    public String updateProduct(@PathVariable Long id, @ModelAttribute Product product) {
        product.setId(id);
        productRepository.save(product);
        return "redirect:/admin/products";
    }
    
    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
        return "redirect:/admin/products";
    }
    // Category Management
    @GetMapping("/categories")
    public String manageCategories(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/categories";
    }
    
    @GetMapping("/categories/create")
    public String showCreateCategoryForm(Model model) {
        model.addAttribute("category", new Category());
        return "admin/create-category";
    }
    
    @PostMapping("/categories/create")
    public String createCategory(@ModelAttribute Category category) {
        categoryRepository.save(category);
        return "redirect:/admin/categories";
    }
    
    @GetMapping("/categories/edit/{id}")
    public String showEditCategoryForm(@PathVariable Long id, Model model) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null) {
            return "redirect:/admin/categories";
        }
        model.addAttribute("category", category);
        return "admin/edit-category";
    }
    
    @PostMapping("/categories/edit/{id}")
    public String updateCategory(@PathVariable Long id, @ModelAttribute Category category) {
        category.setId(id);
        categoryRepository.save(category);
        return "redirect:/admin/categories";
    }
    
    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id) {
        categoryRepository.deleteById(id);
        return "redirect:/admin/categories";
    }
}