package com.app.usermanagement.service;

import com.app.usermanagement.entity.Order;
import com.app.usermanagement.entity.OrderItem;
import com.app.usermanagement.entity.Product;
import com.app.usermanagement.repository.OrderRepository;
import com.app.usermanagement.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    // Order CRUD operations
    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }

    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    public List<Order> findAll() {
        return orderRepository.findAllByOrderByOrderDateDesc();
    }

    public List<Order> findByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    }

    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    // Order status management
    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            order.setStatus(status);
            order.setUpdatedAt(LocalDateTime.now());
            
            // Set delivery date when status changes to DELIVERED
            if (status == Order.OrderStatus.DELIVERED) {
                order.setDeliveryDate(LocalDateTime.now());
            }
            
            return orderRepository.save(order);
        }
        return null;
    }

    public Order updatePaymentStatus(Long orderId, String paymentStatus) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            order.setPaymentStatus(paymentStatus);
            order.setUpdatedAt(LocalDateTime.now());
            return orderRepository.save(order);
        }
        return null;
    }

    public Order updateTrackingNumber(Long orderId, String trackingNumber) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            order.setTrackingNumber(trackingNumber);
            order.setUpdatedAt(LocalDateTime.now());
            return orderRepository.save(order);
        }
        return null;
    }

    // Order statistics
    public Long getTotalOrdersCount() {
        return orderRepository.count();
    }

    public Long getOrdersCountByStatus(Order.OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    public Long getOrdersCountByPaymentStatus(String paymentStatus) {
        return orderRepository.countByPaymentStatus(paymentStatus);
    }

    public BigDecimal getTotalRevenue() {
        return orderRepository.getTotalRevenueByStatus(Order.OrderStatus.DELIVERED);
    }

    public BigDecimal getTotalRevenueByStatus(Order.OrderStatus status) {
        return orderRepository.getTotalRevenueByStatus(status);
    }

    public BigDecimal getTotalRevenueByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.getTotalRevenueByDateRange(startDate, endDate);
    }

    public BigDecimal getAverageOrderValue() {
        return orderRepository.getAverageOrderValueByStatus(Order.OrderStatus.DELIVERED);
    }

    // Customer analytics
    public Long getCustomerOrderCount(Long userId) {
        return orderRepository.countByUserId(userId);
    }

    public BigDecimal getCustomerTotalSpent(Long userId) {
        return orderRepository.getTotalSpentByUserId(userId);
    }

    public List<Object[]> getTopCustomersByOrderCount() {
        return orderRepository.findTopCustomersByOrderCount();
    }

    public List<Object[]> getTopCustomersByTotalSpent() {
        return orderRepository.findTopCustomersByTotalSpent();
    }

    // Recent orders and alerts
    public List<Order> getRecentOrders(int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return orderRepository.findRecentOrders(since);
    }

    public List<Order> getOverduePendingOrders(int hours) {
        LocalDateTime before = LocalDateTime.now().minusHours(hours);
        return orderRepository.findOverduePendingOrders(before);
    }

    // Search and filter
    public List<Order> searchOrdersByCustomer(String name, String email) {
        return orderRepository.findByCustomerNameOrEmailContaining(name, email);
    }

    public Order findByTrackingNumber(String trackingNumber) {
        return orderRepository.findByTrackingNumber(trackingNumber);
    }

    public List<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByOrderDateBetween(startDate, endDate);
    }

    // Order processing
    public Order processOrder(Long orderId) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            
            // Check if all items are in stock
            boolean allInStock = true;
            for (OrderItem item : order.getOrderItems()) {
                Optional<Product> productOptional = productRepository.findById(item.getProductId());
                if (productOptional.isPresent()) {
                    Product product = productOptional.get();
                    if (product.getQuantity() < item.getQuantity()) {
                        allInStock = false;
                        break;
                    }
                } else {
                    allInStock = false;
                    break;
                }
            }
            
            if (allInStock) {
                // Update stock levels
                for (OrderItem item : order.getOrderItems()) {
                    Optional<Product> productOptional = productRepository.findById(item.getProductId());
                    if (productOptional.isPresent()) {
                        Product product = productOptional.get();
                        product.setQuantity(product.getQuantity() - item.getQuantity());
                        productRepository.save(product);
                    }
                }
                
                // Update order status
                order.setStatus(Order.OrderStatus.CONFIRMED);
                order.setUpdatedAt(LocalDateTime.now());
                return orderRepository.save(order);
            }
        }
        return null;
    }

    // Order cancellation
    public Order cancelOrder(Long orderId) {
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if (orderOptional.isPresent()) {
            Order order = orderOptional.get();
            
            // Restore stock levels if order was confirmed
            if (order.getStatus() == Order.OrderStatus.CONFIRMED || 
                order.getStatus() == Order.OrderStatus.PROCESSING) {
                for (OrderItem item : order.getOrderItems()) {
                    Optional<Product> productOptional = productRepository.findById(item.getProductId());
                    if (productOptional.isPresent()) {
                        Product product = productOptional.get();
                        product.setQuantity(product.getQuantity() + item.getQuantity());
                        productRepository.save(product);
                    }
                }
            }
            
            order.setStatus(Order.OrderStatus.CANCELLED);
            order.setUpdatedAt(LocalDateTime.now());
            return orderRepository.save(order);
        }
        return null;
    }

    // Dashboard statistics
    public Long getOrdersCountSince(LocalDateTime startDate) {
        return orderRepository.countOrdersSince(startDate);
    }

    public Long getDeliveredOrdersCountSince(LocalDateTime startDate) {
        return orderRepository.countDeliveredOrdersSince(startDate);
    }
}