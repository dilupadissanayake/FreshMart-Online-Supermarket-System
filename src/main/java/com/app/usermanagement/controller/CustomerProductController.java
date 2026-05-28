package com.app.usermanagement.controller;

import com.app.usermanagement.entity.Product;
import com.app.usermanagement.entity.Category;
import com.app.usermanagement.repository.ProductRepository;
import com.app.usermanagement.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerProductController {

    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping("/products")
    public String browseProducts(@RequestParam(required = false) String category, Model model) {
        List<Product> products;
        if (category != null && !category.isEmpty()) {
            products = productRepository.findAll().stream()
                    .filter(p -> p.getCategory().equals(category))
                    .toList();
        } else {
            products = productRepository.findAll();
        }
        
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("selectedCategory", category);
        return "customer/products";
    }

    @GetMapping("/products/{id}")
    public String viewProduct(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return "redirect:/customer/products";
        }
        model.addAttribute("product", product);
        return "customer/product-detail";
    }
}
