package com.FurnGallery.service.impl;

import com.FurnGallery.model.Product;
import com.FurnGallery.model.Review;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.repository.ReviewRepository;
import com.FurnGallery.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Override
    @Transactional
    public Review addReview(UserDtls user, Product product, Integer rating, String comment) {
        // Check if user already reviewed this product
        if (hasUserReviewed(user, product)) {
            throw new RuntimeException("You have already reviewed this product");
        }

        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(rating);
        review.setComment(comment);
        
        return reviewRepository.save(review);
    }

    @Override
    @Transactional
    public Review updateReview(Integer reviewId, Integer rating, String comment) {
        Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new RuntimeException("Review not found"));
        
        review.setRating(rating);
        review.setComment(comment);
        
        return reviewRepository.save(review);
    }

    @Override
    @Transactional
    public void deleteReview(Integer reviewId) {
        reviewRepository.deleteById(reviewId);
    }

    @Override
    public Review getUserReviewForProduct(UserDtls user, Product product) {
        return reviewRepository.findByUserAndProduct(user, product);
    }

    @Override
    public List<Review> getProductReviews(Product product) {
        return reviewRepository.findByProductOrderByCreatedAtDesc(product);
    }

    @Override
    public Page<Review> getProductReviewsPagination(Product product, Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return reviewRepository.findByProductOrderByCreatedAtDesc(product, pageable);
    }

    @Override
    public List<Review> getUserReviews(UserDtls user) {
        return reviewRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Override
    public Double getAverageRating(Product product) {
        Double avg = reviewRepository.getAverageRatingByProductId(product.getId());
        return avg != null ? Math.round(avg * 10) / 10.0 : 0.0;
    }

    @Override
    public Long getReviewCount(Product product) {
        return reviewRepository.getReviewCountByProductId(product.getId());
    }

    @Override
    public Map<Integer, Long> getRatingDistribution(Product product) {
        List<Object[]> distribution = reviewRepository.getRatingDistribution(product.getId());
        Map<Integer, Long> ratingMap = new HashMap<>();
        
        // Initialize all ratings 1-5 with 0
        for (int i = 1; i <= 5; i++) {
            ratingMap.put(i, 0L);
        }
        
        // Fill actual counts
        for (Object[] row : distribution) {
            Integer rating = (Integer) row[0];
            Long count = (Long) row[1];
            ratingMap.put(rating, count);
        }
        
        return ratingMap;
    }

    @Override
    public boolean hasUserReviewed(UserDtls user, Product product) {
        return reviewRepository.existsByUserAndProduct(user, product);
    }

    // ========== ADMIN METHODS IMPLEMENTATIONS ==========

    @Override
    public List<Review> getAllReviews() {
        return reviewRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public Page<Review> getAllReviewsPagination(Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return reviewRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Override
    public long getTotalReviewCount() {
        return reviewRepository.count();
    }

    @Override
    public List<Review> searchReviews(String query) {
        return reviewRepository.searchReviews(query);
    }

    @Override
    public Page<Review> searchReviewsPagination(String query, Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return reviewRepository.searchReviewsPagination(query, pageable);
    }

    @Override
    @Transactional
    public void deleteReviewByAdmin(Integer reviewId) {
        Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new RuntimeException("Review not found"));
        reviewRepository.delete(review);
    }

    @Override
    @Transactional
    public Review updateReviewByAdmin(Integer reviewId, Integer rating, String comment) {
        Review review = reviewRepository.findById(reviewId)
            .orElseThrow(() -> new RuntimeException("Review not found"));
        
        review.setRating(rating);
        review.setComment(comment);
        review.setUpdatedAt(LocalDateTime.now());
        
        return reviewRepository.save(review);
    }

    @Override
    public Review getReviewById(Integer reviewId) {
        return reviewRepository.findById(reviewId)
            .orElseThrow(() -> new RuntimeException("Review not found with ID: " + reviewId));
    }

    @Override
    public Map<String, Object> getReviewStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalReviews", getTotalReviewCount());
        stats.put("uniqueReviewers", getUniqueReviewersCount());
        stats.put("productsWithReviews", getProductsWithReviewsCount());
        
        // Get average rating across all products
        Double globalAvg = reviewRepository.getGlobalAverageRating();
        stats.put("globalAverageRating", globalAvg != null ? Math.round(globalAvg * 10) / 10.0 : 0.0);
        
        // Get rating distribution across all reviews
        List<Object[]> distribution = reviewRepository.getGlobalRatingDistribution();
        Map<Integer, Long> ratingDistribution = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            ratingDistribution.put(i, 0L);
        }
        for (Object[] row : distribution) {
            Integer rating = (Integer) row[0];
            Long count = (Long) row[1];
            ratingDistribution.put(rating, count);
        }
        stats.put("ratingDistribution", ratingDistribution);
        
        return stats;
    }

    @Override
    public long getUniqueReviewersCount() {
        return reviewRepository.countDistinctUsers();
    }

    @Override
    public long getProductsWithReviewsCount() {
        return reviewRepository.countDistinctProducts();
    }
}