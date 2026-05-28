package com.app.usermanagement.service;

import com.app.usermanagement.entity.Feedback;
import com.app.usermanagement.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    // Basic CRUD operations
    public Feedback saveFeedback(Feedback feedback) {
        return feedbackRepository.save(feedback);
    }

    public Optional<Feedback> findById(Long id) {
        return feedbackRepository.findById(id);
    }

    public List<Feedback> findAll() {
        return feedbackRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Feedback> findByUserId(Long userId) {
        return feedbackRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public void deleteFeedback(Long id) {
        feedbackRepository.deleteById(id);
    }

    // Customer feedback operations
    public Feedback createFeedback(Long userId, Long orderId, Integer rating, String title, 
                                 String message, Feedback.FeedbackCategory category, 
                                 Boolean isPublic, Boolean isAnonymous) {
        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setOrderId(orderId);
        feedback.setRating(rating);
        feedback.setTitle(title);
        feedback.setMessage(message);
        feedback.setCategory(category);
        feedback.setIsPublic(isPublic);
        feedback.setIsAnonymous(isAnonymous);
        feedback.setStatus(Feedback.FeedbackStatus.PENDING);
        
        return feedbackRepository.save(feedback);
    }

    // Admin operations
    public Feedback updateFeedbackStatus(Long feedbackId, Feedback.FeedbackStatus status) {
        Optional<Feedback> feedbackOptional = feedbackRepository.findById(feedbackId);
        if (feedbackOptional.isPresent()) {
            Feedback feedback = feedbackOptional.get();
            feedback.setStatus(status);
            feedback.setUpdatedAt(LocalDateTime.now());
            return feedbackRepository.save(feedback);
        }
        return null;
    }

    public Feedback addAdminReply(Long feedbackId, String adminReply, Long adminId) {
        Optional<Feedback> feedbackOptional = feedbackRepository.findById(feedbackId);
        if (feedbackOptional.isPresent()) {
            Feedback feedback = feedbackOptional.get();
            feedback.setAdminReply(adminReply);
            feedback.setAdminReplyDate(LocalDateTime.now());
            feedback.setAdminRepliedBy(adminId);
            feedback.setStatus(Feedback.FeedbackStatus.REPLIED);
            feedback.setUpdatedAt(LocalDateTime.now());
            return feedbackRepository.save(feedback);
        }
        return null;
    }

    public Feedback updateAdminReply(Long feedbackId, String adminReply) {
        Optional<Feedback> feedbackOptional = feedbackRepository.findById(feedbackId);
        if (feedbackOptional.isPresent()) {
            Feedback feedback = feedbackOptional.get();
            feedback.setAdminReply(adminReply);
            feedback.setUpdatedAt(LocalDateTime.now());
            return feedbackRepository.save(feedback);
        }
        return null;
    }

    // Status management
    public Feedback markAsReviewed(Long feedbackId) {
        return updateFeedbackStatus(feedbackId, Feedback.FeedbackStatus.REVIEWED);
    }

    public Feedback markAsClosed(Long feedbackId) {
        return updateFeedbackStatus(feedbackId, Feedback.FeedbackStatus.CLOSED);
    }

    // Public feedback operations
    public List<Feedback> getPublicFeedback() {
        return feedbackRepository.findByIsPublicTrueOrderByCreatedAtDesc();
    }

    public List<Feedback> getPublicFeedbackByStatus(Feedback.FeedbackStatus status) {
        return feedbackRepository.findByIsPublicTrueAndStatusOrderByCreatedAtDesc(status);
    }

    public List<Feedback> getTopRatedFeedback() {
        return feedbackRepository.findTopRatedFeedback();
    }

    // Statistics and analytics
    public Long getTotalFeedbackCount() {
        return feedbackRepository.count();
    }

    public Long getFeedbackCountByStatus(Feedback.FeedbackStatus status) {
        return feedbackRepository.countByStatus(status);
    }

    public Long getPendingFeedbackCount() {
        return feedbackRepository.countPendingFeedback();
    }

    public Long getRepliedFeedbackCount() {
        return feedbackRepository.countRepliedFeedback();
    }

    public Double getAverageRating() {
        return feedbackRepository.getAverageRating();
    }

    public Double getAverageRatingSince(LocalDateTime since) {
        return feedbackRepository.getAverageRatingSince(since);
    }

    public List<Object[]> getRatingDistribution() {
        return feedbackRepository.getRatingDistribution();
    }

    // Recent feedback
    public List<Feedback> getRecentFeedback(int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return feedbackRepository.findRecentFeedback(since);
    }

    public List<Feedback> getOverduePendingFeedback(int hours) {
        LocalDateTime before = LocalDateTime.now().minusHours(hours);
        return feedbackRepository.findOverduePendingFeedback(before);
    }

    public List<Feedback> getUnrepliedFeedback() {
        return feedbackRepository.findUnrepliedFeedback();
    }

    // Search and filter
    public List<Feedback> searchFeedback(String keyword) {
        return feedbackRepository.findByTitleOrMessageContaining(keyword);
    }

    public List<Feedback> searchUserFeedback(Long userId, String keyword) {
        return feedbackRepository.findByUserIdAndTitleOrMessageContaining(userId, keyword);
    }

    public List<Feedback> getFeedbackByCategory(Feedback.FeedbackCategory category) {
        return feedbackRepository.findByCategoryOrderByCreatedAtDesc(category);
    }

    public List<Feedback> getFeedbackByRating(Integer rating) {
        return feedbackRepository.findByRatingOrderByCreatedAtDesc(rating);
    }

    public List<Feedback> getFeedbackByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return feedbackRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(startDate, endDate);
    }

    public List<Feedback> getFeedbackByOrder(Long orderId) {
        return feedbackRepository.findByOrderIdOrderByCreatedAtDesc(orderId);
    }

    // Admin dashboard statistics
    public Long getFeedbackCountSince(LocalDateTime startDate) {
        return feedbackRepository.countFeedbackSince(startDate);
    }

    public List<Feedback> getFeedbackByDateRangeAndStatus(LocalDateTime startDate, LocalDateTime endDate, 
                                                         Feedback.FeedbackStatus status) {
        return feedbackRepository.findByDateRangeAndStatus(startDate, endDate, status);
    }

    // Rating analysis
    public List<Feedback> getHighRatedFeedback(Integer minRating) {
        return feedbackRepository.findByRatingGreaterThanEqualOrderByCreatedAtDesc(minRating);
    }

    public List<Feedback> getLowRatedFeedback(Integer maxRating) {
        return feedbackRepository.findByRatingLessThanEqualOrderByCreatedAtDesc(maxRating);
    }

    // Admin reply management
    public List<Feedback> getFeedbackWithAdminReplies() {
        return feedbackRepository.findByAdminReplyIsNotNullOrderByAdminReplyDateDesc();
    }

    public List<Feedback> getFeedbackByAdmin(Long adminId) {
        return feedbackRepository.findByAdminRepliedByOrderByAdminReplyDateDesc(adminId);
    }

    // Feedback validation
    public boolean canUserSubmitFeedback(Long userId, Long orderId) {
        // Check if user has already submitted feedback for this order
        List<Feedback> existingFeedback = feedbackRepository.findByOrderIdOrderByCreatedAtDesc(orderId);
        return existingFeedback.stream()
                .noneMatch(feedback -> feedback.getUserId().equals(userId));
    }

    public boolean isValidRating(Integer rating) {
        return rating != null && rating >= 1 && rating <= 5;
    }

    public boolean isValidFeedback(Feedback feedback) {
        return feedback.getTitle() != null && !feedback.getTitle().trim().isEmpty() &&
               feedback.getMessage() != null && !feedback.getMessage().trim().isEmpty() &&
               isValidRating(feedback.getRating()) &&
               feedback.getCategory() != null;
    }
}