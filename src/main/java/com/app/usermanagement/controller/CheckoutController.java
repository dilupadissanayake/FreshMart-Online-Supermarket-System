package com.app.usermanagement.controller;

import com.app.usermanagement.entity.Product;
import com.app.usermanagement.entity.Order;
import com.app.usermanagement.entity.OrderItem;
import com.app.usermanagement.entity.User;
import com.app.usermanagement.repository.ProductRepository;
import com.app.usermanagement.repository.OrderRepository;
import com.app.usermanagement.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    public static class CheckoutItem {
        private Long productId;
        private Integer qty;

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQty() { return qty; }
        public void setQty(Integer qty) { this.qty = qty; }
    }

    private final ProductRepository productRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserService userService;

    public CheckoutController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> checkout(@RequestBody List<CheckoutItem> items, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Authentication required");
        }
        
        if (items == null || items.isEmpty()) {
            return ResponseEntity.badRequest().body("Cart is empty");
        }

        // Get user information
        String email = authentication.getName();
        Optional<User> userOptional = userService.findByEmail(email);
        if (userOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("User not found");
        }
        User user = userOptional.get();

        // Create order
        Order order = new Order();
        order.setUserId(user.getUserId());
        order.setStatus(Order.OrderStatus.PENDING);
        order.setShippingAddress(user.getAddress());
        order.setCustomerName(user.getName());
        order.setCustomerEmail(user.getEmail());
        order.setCustomerPhone(user.getPhone());
        order.setPaymentMethod("CASH_ON_DELIVERY"); // Default payment method
        order.setPaymentStatus("PENDING");
        order.setShippingMethod("STANDARD"); // Default shipping method
        
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CheckoutItem item : items) {
            if (item.getProductId() == null || item.getQty() == null) {
                return ResponseEntity.badRequest().body("Each item must have productId and qty");
            }
            Long productId = item.getProductId();
            int qty = item.getQty();
            if (qty <= 0) {
                return ResponseEntity.badRequest().body("Quantity must be positive");
            }

            Optional<Product> opt = productRepository.findById(productId);
            if (opt.isEmpty()) {
                return ResponseEntity.badRequest().body("Product not found: " + productId);
            }
            Product product = opt.get();
            Integer current = product.getQuantity() == null ? 0 : product.getQuantity();
            if (current < qty) {
                return ResponseEntity.badRequest().body("Insufficient stock for product: " + product.getTitle());
            }
            
            // Update product stock
            product.setQuantity(current - qty);
            productRepository.save(product);
            
            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductTitle(product.getTitle());
            orderItem.setProductPrice(product.getPrice());
            orderItem.setQuantity(qty);
            orderItem.setUnit(product.getUnit());
            orderItem.setProductCategory(product.getCategory());
            orderItem.setProductImageUrl(product.getImageUrl());
            orderItem.setProductDescription(product.getDescription());
            orderItem.setDiscountAmount(BigDecimal.ZERO); // No discount for now
            orderItem.setTaxAmount(BigDecimal.ZERO); // No tax for now
            orderItem.setFinalPrice(product.getPrice());
            orderItem.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(qty)));
            orderItem.setOrder(order);
            
            orderItems.add(orderItem);
            totalAmount = totalAmount.add(orderItem.getSubtotal());
        }

        // Set order total and items
        order.setTotalAmount(totalAmount);
        order.setOrderItems(orderItems);
        
        // Save order first to get the ID
        Order savedOrder = orderRepository.save(order);
        
        // Set orderId for all order items
        for (OrderItem item : orderItems) {
            item.setOrderId(savedOrder.getId());
        }
        
        // Save order items with proper orderId
        orderRepository.save(savedOrder);
        
        return ResponseEntity.ok().body("Order placed successfully! Order ID: " + savedOrder.getId());
    }
}


