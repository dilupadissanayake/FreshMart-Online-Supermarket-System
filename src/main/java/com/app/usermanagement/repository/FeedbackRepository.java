package com.app.usermanagement.repository;

import com.app.usermanagement.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    
    // Basic queries
    List<Feedback> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Feedback> findAllByOrderByCreatedAtDesc();
    
    // Status-based queries
 List<Feedback> findByStatusOrderByCreatedAtDesc(Feedback.FeedbackStatus status);
    List<Feedback> findByCategoryOrderByCreatedAtDesc(Feedback.FeedbackCategory category);
    
    // Rating-based queries
    List<Feedback> findByRatingOrderByCreatedAtDesc(Integer rating);
    List<Feedback> findByRatingGreaterThanEqualOrderByCreatedAtDesc(Integer minRating);
    List<Feedback> findByRatingLessThanEqualOrderByCreatedAtDesc(Integer maxRating);
    
    // Public feedback queries
    List<Feedback> findByIsPublicTrueOrderByCreatedAtDesc();
    List<Feedback> findByIsPublicTrueAndStatusOrderByCreatedAtDesc(Feedback.FeedbackStatus status);
    
    // Date range queries
    List<Feedback> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime startDate, LocalDateTime endDate);
    List<Feedback> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime since);
    
    // Order-related queries
    List<Feedback> findByOrderIdOrderByCreatedAtDesc(Long orderId);
    List<Feedback> findByOrderIdIsNotNullOrderByCreatedAtDesc();
    
    // Admin reply queries
    List<Feedback> findByAdminReplyIsNotNullOrderByAdminReplyDateDesc();
    List<Feedback> findByAdminRepliedByOrderByAdminReplyDateDesc(Long adminId);
    
    // Statistics queries
    @Query("SELECT COUNT(f) FROM Feedback f WHERE f.status = :status")
    Long countByStatus(@Param("status") Feedback.FeedbackStatus status);
    
    @Query("SELECT COUNT(f) FROM Feedback f WHERE f.rating = :rating")
    Long countByRating(@Param("rating") Integer rating);
    
    @Query("SELECT COUNT(f) FROM Feedback f WHERE f.rating >= :minRating")
    Long countByRatingGreaterThanEqual(@Param("minRating") Integer minRating);
    
    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.isPublic = true")
    Double getAverageRating();
    
    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.createdAt >= :since")
    Double getAverageRatingSince(@Param("since") LocalDateTime since);
    
    @Query("SELECT f.rating, COUNT(f) FROM Feedback f WHERE f.isPublic = true GROUP BY f.rating ORDER BY f.rating DESC")
    List<Object[]> getRatingDistribution();
    
    // Recent feedback queries
    @Query("SELECT f FROM Feedback f WHERE f.createdAt >= :since ORDER BY f.createdAt DESC")
    List<Feedback> findRecentFeedback(@Param("since") LocalDateTime since);
    
    @Query("SELECT f FROM Feedback f WHERE f.status = 'PENDING' AND f.createdAt < :before ORDER BY f.createdAt ASC")
    List<Feedback> findOverduePendingFeedback(@Param("before") LocalDateTime before);
    
    // Search queries
    @Query("SELECT f FROM Feedback f WHERE f.title LIKE %:keyword% OR f.message LIKE %:keyword% ORDER BY f.createdAt DESC")
    List<Feedback> findByTitleOrMessageContaining(@Param("keyword") String keyword);
    
    @Query("SELECT f FROM Feedback f WHERE f.userId = :userId AND (f.title LIKE %:keyword% OR f.message LIKE %:keyword%) ORDER BY f.createdAt DESC")
    List<Feedback> findByUserIdAndTitleOrMessageContaining(@Param("userId") Long userId, @Param("keyword") String keyword);
    
    // Dashboard statistics
    @Query("SELECT COUNT(f) FROM Feedback f WHERE f.createdAt >= :startDate")
    Long countFeedbackSince(@Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT COUNT(f) FROM Feedback f WHERE f.status = 'PENDING'")
    Long countPendingFeedback();
    
    @Query("SELECT COUNT(f) FROM Feedback f WHERE f.adminReply IS NOT NULL")
    Long countRepliedFeedback();
    
    // Top feedback by rating
    @Query("SELECT f FROM Feedback f WHERE f.rating = 5 AND f.isPublic = true ORDER BY f.createdAt DESC")
    List<Feedback> findTopRatedFeedback();
    
    // Feedback without admin reply
    @Query("SELECT f FROM Feedback f WHERE f.adminReply IS NULL ORDER BY f.createdAt ASC")
    List<Feedback> findUnrepliedFeedback();
    
    // Feedback by date range and status
    @Query("SELECT f FROM Feedback f WHERE f.createdAt BETWEEN :startDate AND :endDate AND f.status = :status ORDER BY f.createdAt DESC")
    List<Feedback> findByDateRangeAndStatus(@Param("startDate") LocalDateTime startDate, 
                                          @Param("endDate") LocalDateTime endDate, 
                                          @Param("status") Feedback.FeedbackStatus status);
}