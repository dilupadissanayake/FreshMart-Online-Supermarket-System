package com.app.usermanagement.controller;

import com.app.usermanagement.entity.Feedback;
import com.app.usermanagement.entity.User;
import com.app.usermanagement.service.FeedbackService;
import com.app.usermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;
    
    @Autowired
    private UserService userService;

    // Customer feedback pages
    @GetMapping("/customer/feedback")
    public String customerFeedback(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        Optional<User> userOptional = userService.findByEmail(email);
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            List<Feedback> userFeedback = feedbackService.findByUserId(user.getUserId());
            model.addAttribute("user", user);
            model.addAttribute("feedback", userFeedback);
            model.addAttribute("categories", Feedback.FeedbackCategory.values());
        }
        
        return "customer/feedback";
    }

    @GetMapping("/customer/feedback/create")
    public String createFeedbackForm(@RequestParam(required = false) Long orderId, 
                                   Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        Optional<User> userOptional = userService.findByEmail(email);
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            model.addAttribute("user", user);
            model.addAttribute("orderId", orderId);
            model.addAttribute("categories", Feedback.FeedbackCategory.values());
            model.addAttribute("feedback", new Feedback());
        }
        
        return "customer/create-feedback";
    }

    @PostMapping("/customer/feedback/create")
    public String createFeedback(@ModelAttribute Feedback feedback,
                               @RequestParam(required = false) Long orderId,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        Optional<User> userOptional = userService.findByEmail(email);
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            
            // Validate feedback
            if (!feedbackService.isValidFeedback(feedback)) {
                redirectAttributes.addFlashAttribute("error", "Please fill in all required fields correctly.");
                return "redirect:/customer/feedback/create" + (orderId != null ? "?orderId=" + orderId : "");
            }

            // Check if user can submit feedback for this order
            if (orderId != null && !feedbackService.canUserSubmitFeedback(user.getUserId(), orderId)) {
                redirectAttributes.addFlashAttribute("error", "You have already submitted feedback for this order.");
                return "redirect:/customer/feedback";
            }

            // Create feedback
            Feedback createdFeedback = feedbackService.createFeedback(
                user.getUserId(),
                orderId,
                feedback.getRating(),
                feedback.getTitle(),
                feedback.getMessage(),
                feedback.getCategory(),
                feedback.getIsPublic(),
                feedback.getIsAnonymous()
            );

            if (createdFeedback != null) {
                redirectAttributes.addFlashAttribute("success", "Feedback submitted successfully!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Failed to submit feedback. Please try again.");
            }
        }
        
        return "redirect:/customer/feedback";
    }

    @GetMapping("/customer/feedback/{id}")
    public String viewFeedback(@PathVariable Long id, Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        Optional<User> userOptional = userService.findByEmail(email);
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            Optional<Feedback> feedbackOptional = feedbackService.findById(id);
            
            if (feedbackOptional.isPresent()) {
                Feedback feedback = feedbackOptional.get();
                // Check if user owns this feedback
                if (feedback.getUserId().equals(user.getUserId())) {
                    model.addAttribute("feedback", feedback);
                    model.addAttribute("user", user);
                    return "customer/feedback-detail";
                }
            }
        }
        
        return "redirect:/customer/feedback";
    }

    // Admin feedback management
    @GetMapping("/admin/feedback")
    public String adminFeedback(@RequestParam(required = false) String status,
                               @RequestParam(required = false) String category,
                               @RequestParam(required = false) String search,
                               Model model) {
        List<Feedback> feedbackList;
        
        if (search != null && !search.trim().isEmpty()) {
            feedbackList = feedbackService.searchFeedback(search);
        } else if (status != null && !status.isEmpty()) {
            try {
                Feedback.FeedbackStatus feedbackStatus = Feedback.FeedbackStatus.valueOf(status.toUpperCase());
                feedbackList = feedbackService.getPublicFeedbackByStatus(feedbackStatus);
            } catch (IllegalArgumentException e) {
                feedbackList = feedbackService.findAll();
            }
        } else if (category != null && !category.isEmpty()) {
            try {
                Feedback.FeedbackCategory feedbackCategory = Feedback.FeedbackCategory.valueOf(category.toUpperCase());
                feedbackList = feedbackService.getFeedbackByCategory(feedbackCategory);
            } catch (IllegalArgumentException e) {
                feedbackList = feedbackService.findAll();
            }
        } else {
            feedbackList = feedbackService.findAll();
        }
        
        model.addAttribute("feedback", feedbackList);
        model.addAttribute("categories", Feedback.FeedbackCategory.values());
        model.addAttribute("statuses", Feedback.FeedbackStatus.values());
        
        // Add statistics
        model.addAttribute("totalFeedback", feedbackService.getTotalFeedbackCount());
        model.addAttribute("pendingFeedback", feedbackService.getPendingFeedbackCount());
        model.addAttribute("repliedFeedback", feedbackService.getRepliedFeedbackCount());
        model.addAttribute("averageRating", feedbackService.getAverageRating());
        
        return "admin/feedback";
    }

    @GetMapping("/admin/feedback/{id}")
    public String adminViewFeedback(@PathVariable Long id, Model model) {
        Optional<Feedback> feedbackOptional = feedbackService.findById(id);
        if (feedbackOptional.isPresent()) {
            model.addAttribute("feedback", feedbackOptional.get());
            return "admin/feedback-detail";
        }
        return "redirect:/admin/feedback";
    }

    @PostMapping("/admin/feedback/{id}/reply")
    public String addAdminReply(@PathVariable Long id, 
                               @RequestParam String adminReply,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        Optional<User> userOptional = userService.findByEmail(email);
        
        if (userOptional.isPresent()) {
            User admin = userOptional.get();
            Feedback updatedFeedback = feedbackService.addAdminReply(id, adminReply, admin.getUserId());
            
            if (updatedFeedback != null) {
                redirectAttributes.addFlashAttribute("success", "Reply added successfully!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Failed to add reply. Please try again.");
            }
        }
        
        return "redirect:/admin/feedback/" + id;
    }

    @PostMapping("/admin/feedback/{id}/status")
    public String updateFeedbackStatus(@PathVariable Long id, 
                                     @RequestParam Feedback.FeedbackStatus status,
                                     RedirectAttributes redirectAttributes) {
        Feedback updatedFeedback = feedbackService.updateFeedbackStatus(id, status);
        
        if (updatedFeedback != null) {
            redirectAttributes.addFlashAttribute("success", "Feedback status updated successfully!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to update status. Please try again.");
        }
        
        return "redirect:/admin/feedback/" + id;
    }

    @PostMapping("/admin/feedback/{id}/delete")
    public String deleteFeedback(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            feedbackService.deleteFeedback(id);
            redirectAttributes.addFlashAttribute("success", "Feedback deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete feedback. Please try again.");
        }
        
        return "redirect:/admin/feedback";
    }

    // Public feedback page (for displaying public feedback)
    @GetMapping("/feedback")
    public String publicFeedback(Model model) {
        List<Feedback> publicFeedback = feedbackService.getPublicFeedback();
        model.addAttribute("feedback", publicFeedback);
        model.addAttribute("averageRating", feedbackService.getAverageRating());
        model.addAttribute("ratingDistribution", feedbackService.getRatingDistribution());
        return "public/feedback";
    }

    // API endpoints for AJAX requests
    @GetMapping("/api/feedback/stats")
    @ResponseBody
    public Object getFeedbackStats() {
        return new Object() {
            public final Long total = feedbackService.getTotalFeedbackCount();
            public final Long pending = feedbackService.getPendingFeedbackCount();
            public final Long replied = feedbackService.getRepliedFeedbackCount();
            public final Double averageRating = feedbackService.getAverageRating();
        };
    }
}