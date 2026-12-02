package com.FurnGallery.service;

import com.FurnGallery.model.Product;
import com.FurnGallery.model.Review;
import com.FurnGallery.model.UserDtls;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface ReviewService {
    
    // User methods
    Review addReview(UserDtls user, Product product, Integer rating, String comment);
    
    Review updateReview(Integer reviewId, Integer rating, String comment);
    
    void deleteReview(Integer reviewId);
    
    Review getUserReviewForProduct(UserDtls user, Product product);
    
    List<Review> getProductReviews(Product product);
    
    Page<Review> getProductReviewsPagination(Product product, Integer pageNo, Integer pageSize);
    
    List<Review> getUserReviews(UserDtls user);
    
    Double getAverageRating(Product product);
    
    Long getReviewCount(Product product);
    
    Map<Integer, Long> getRatingDistribution(Product product);
    
    boolean hasUserReviewed(UserDtls user, Product product);
    
    // ========== ADMIN METHODS ==========
    
    /**
     * Get all reviews for admin management
     */
    List<Review> getAllReviews();
    
    /**
     * Get all reviews with pagination
     */
    Page<Review> getAllReviewsPagination(Integer pageNo, Integer pageSize);
    
    /**
     * Get total count of all reviews
     */
    long getTotalReviewCount();
    
    /**
     * Search reviews by user name, product name, or comment
     */
    List<Review> searchReviews(String query);
    
    /**
     * Search reviews with pagination
     */
    Page<Review> searchReviewsPagination(String query, Integer pageNo, Integer pageSize);
    
    /**
     * Delete review by admin (no ownership check)
     */
    void deleteReviewByAdmin(Integer reviewId);
    
    /**
     * Update review by admin (no ownership check)
     */
    Review updateReviewByAdmin(Integer reviewId, Integer rating, String comment);
    
    /**
     * Get review by ID (for admin editing)
     */
    Review getReviewById(Integer reviewId);
    
    /**
     * Get review statistics for admin dashboard
     */
    Map<String, Object> getReviewStats();
    
    /**
     * Get all unique users who have reviewed
     */
    long getUniqueReviewersCount();
    
    /**
     * Get count of products with reviews
     */
    long getProductsWithReviewsCount();
}