package com.app.usermanagement.repository;

import com.app.usermanagement.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Basic order queries
    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);
    List<Order> findAllByOrderByOrderDateDesc();
    
    // Status-based queries
    @Query("SELECT o FROM Order o WHERE o.status = :status ORDER BY o.orderDate DESC")
    List<Order> findByStatusOrderByOrderDateDesc(@Param("status") Order.OrderStatus status);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    Long countByStatus(@Param("status") Order.OrderStatus status);
    
    // Payment status queries
    @Query("SELECT o FROM Order o WHERE o.paymentStatus = :paymentStatus ORDER BY o.orderDate DESC")
    List<Order> findByPaymentStatusOrderByOrderDateDesc(@Param("paymentStatus") String paymentStatus);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.paymentStatus = :paymentStatus")
    Long countByPaymentStatus(@Param("paymentStatus") String paymentStatus);
    
    // Date range queries
    @Query("SELECT o FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate ORDER BY o.orderDate DESC")
    List<Order> findByOrderDateBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    List<Order> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Revenue and statistics queries
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = :status")
    BigDecimal getTotalRevenueByStatus(@Param("status") Order.OrderStatus status);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.paymentStatus = :paymentStatus")
    BigDecimal getTotalRevenueByPaymentStatus(@Param("paymentStatus") String paymentStatus);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate")
    BigDecimal getTotalRevenueByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT AVG(o.totalAmount) FROM Order o WHERE o.status = :status")
    BigDecimal getAverageOrderValueByStatus(@Param("status") Order.OrderStatus status);
    
    // Customer-specific queries
    @Query("SELECT o FROM Order o WHERE o.customerEmail = :email ORDER BY o.orderDate DESC")
    List<Order> findByCustomerEmailOrderByOrderDateDesc(@Param("email") String email);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.userId = :userId")
    Long countByUserId(@Param("userId") Long userId);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.userId = :userId")
    BigDecimal getTotalSpentByUserId(@Param("userId") Long userId);
    
    // Recent orders queries
    @Query("SELECT o FROM Order o WHERE o.orderDate >= :since ORDER BY o.orderDate DESC")
    List<Order> findRecentOrders(@Param("since") LocalDateTime since);
    
    @Query("SELECT o FROM Order o WHERE o.status = 'PENDING' AND o.orderDate < :before ORDER BY o.orderDate ASC")
    List<Order> findOverduePendingOrders(@Param("before") LocalDateTime before);
    
    // Search queries
    @Query("SELECT o FROM Order o WHERE o.customerName LIKE %:name% OR o.customerEmail LIKE %:email% ORDER BY o.orderDate DESC")
    List<Order> findByCustomerNameOrEmailContaining(@Param("name") String name, @Param("email") String email);
    
    @Query("SELECT o FROM Order o WHERE o.trackingNumber = :trackingNumber")
    Order findByTrackingNumber(@Param("trackingNumber") String trackingNumber);
    
    // Dashboard statistics
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderDate >= :startDate")
    Long countOrdersSince(@Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'DELIVERED' AND o.deliveryDate >= :startDate")
    Long countDeliveredOrdersSince(@Param("startDate") LocalDateTime startDate);
    
    // Top customers by order count
    @Query("SELECT o.userId, COUNT(o) as orderCount FROM Order o GROUP BY o.userId ORDER BY orderCount DESC")
    List<Object[]> findTopCustomersByOrderCount();
    
    // Top customers by total spent
    @Query("SELECT o.userId, SUM(o.totalAmount) as totalSpent FROM Order o GROUP BY o.userId ORDER BY totalSpent DESC")
    List<Object[]> findTopCustomersByTotalSpent();
}