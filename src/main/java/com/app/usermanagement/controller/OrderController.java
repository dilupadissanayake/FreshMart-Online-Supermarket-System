package com.app.usermanagement.controller;

import com.app.usermanagement.entity.Order;
import com.app.usermanagement.entity.User;
import com.app.usermanagement.repository.OrderRepository;
import com.app.usermanagement.service.UserService;
import com.app.usermanagement.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private OrderService orderService;

    // Customer order history
    @GetMapping("/customer/orders")
    public String customerOrders(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        Optional<User> userOptional = userService.findByEmail(email);
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            List<Order> orders = orderRepository.findByUserIdOrderByOrderDateDesc(user.getUserId());
            model.addAttribute("orders", orders);
            model.addAttribute("user", user);
        }
        
        return "customer/orders";
    }

    // Admin order management
    @GetMapping("/admin/orders")
    public String adminOrders(Model model) {
        List<Order> orders = orderRepository.findAllByOrderByOrderDateDesc();
        model.addAttribute("orders", orders);
        
        // Add order statistics
        model.addAttribute("totalOrders", orderRepository.count());
        model.addAttribute("pendingOrders", orderRepository.countByStatus(Order.OrderStatus.PENDING));
        model.addAttribute("confirmedOrders", orderRepository.countByStatus(Order.OrderStatus.CONFIRMED));
        model.addAttribute("deliveredOrders", orderRepository.countByStatus(Order.OrderStatus.DELIVERED));
        
        return "admin/orders";
    }

    // View specific order details
    @GetMapping("/admin/orders/{id}")
    public String viewOrder(@PathVariable Long id, Model model) {
        Optional<Order> orderOptional = orderRepository.findById(id);
        if (orderOptional.isPresent()) {
            model.addAttribute("order", orderOptional.get());
            return "admin/order-detail";
        }
        return "redirect:/admin/orders";
    }

    // Update order status
    @PostMapping("/admin/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam Order.OrderStatus status) {
        Order updatedOrder = orderService.updateOrderStatus(id, status);
        if (updatedOrder != null) {
            return "redirect:/admin/orders?success=status_updated";
        } else {
            return "redirect:/admin/orders?error=order_not_found";
        }
    }

    // Customer order details
    @GetMapping("/customer/orders/{id}")
    public String customerOrderDetail(@PathVariable Long id, Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        Optional<User> userOptional = userService.findByEmail(email);
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            Optional<Order> orderOptional = orderRepository.findById(id);
            if (orderOptional.isPresent()) {
                Order order = orderOptional.get();
                // Check if the order belongs to the current user
                if (order.getUserId().equals(user.getUserId())) {
                    model.addAttribute("order", order);
                    return "customer/order-detail";
                }
            }
        }
        
        return "redirect:/customer/orders";
    }

    // Update payment status
    @PostMapping("/admin/orders/{id}/payment-status")
    public String updatePaymentStatus(@PathVariable Long id, @RequestParam String paymentStatus) {
        Order updatedOrder = orderService.updatePaymentStatus(id, paymentStatus);
        if (updatedOrder != null) {
            return "redirect:/admin/orders?success=payment_status_updated";
        } else {
            return "redirect:/admin/orders?error=order_not_found";
        }
    }

    // Update tracking number
    @PostMapping("/admin/orders/{id}/tracking")
    public String updateTrackingNumber(@PathVariable Long id, @RequestParam String trackingNumber) {
        Order updatedOrder = orderService.updateTrackingNumber(id, trackingNumber);
        if (updatedOrder != null) {
            return "redirect:/admin/orders?success=tracking_updated";
        } else {
            return "redirect:/admin/orders?error=order_not_found";
        }
    }

    // Process order (confirm and update stock)
    @PostMapping("/admin/orders/{id}/process")
    public String processOrder(@PathVariable Long id) {
        Order processedOrder = orderService.processOrder(id);
        if (processedOrder != null) {
            return "redirect:/admin/orders?success=order_processed";
        } else {
            return "redirect:/admin/orders?error=insufficient_stock";
        }
    }

    // Cancel order
    @PostMapping("/admin/orders/{id}/cancel")
    public String cancelOrder(@PathVariable Long id) {
        Order cancelledOrder = orderService.cancelOrder(id);
        if (cancelledOrder != null) {
            return "redirect:/admin/orders?success=order_cancelled";
        } else {
            return "redirect:/admin/orders?error=order_not_found";
        }
    }
}