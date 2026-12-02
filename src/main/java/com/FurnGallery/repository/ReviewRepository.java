package com.FurnGallery.repository;

import com.FurnGallery.model.Product;
import com.FurnGallery.model.Review;
import com.FurnGallery.model.UserDtls;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    
    // ========== USER METHODS ==========
    
    List<Review> findByProductOrderByCreatedAtDesc(Product product);
    
    Page<Review> findByProductOrderByCreatedAtDesc(Product product, Pageable pageable);
    
    List<Review> findByUserOrderByCreatedAtDesc(UserDtls user);
    
    Review findByUserAndProduct(UserDtls user, Product product);
    
    boolean existsByUserAndProduct(UserDtls user, Product product);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.id = :productId")
    Double getAverageRatingByProductId(@Param("productId") Integer productId);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.product.id = :productId")
    Long getReviewCountByProductId(@Param("productId") Integer productId);
    
    @Query("SELECT r.rating, COUNT(r) FROM Review r WHERE r.product.id = :productId GROUP BY r.rating")
    List<Object[]> getRatingDistribution(@Param("productId") Integer productId);
    
    // ========== ADMIN METHODS ==========
    
    @Query("SELECT r FROM Review r ORDER BY r.createdAt DESC")
    List<Review> findAllByOrderByCreatedAtDesc();
    
    @Query("SELECT r FROM Review r ORDER BY r.createdAt DESC")
    Page<Review> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    @Query("SELECT AVG(r.rating) FROM Review r")
    Double getGlobalAverageRating();
    
    @Query("SELECT r.rating, COUNT(r) FROM Review r GROUP BY r.rating ORDER BY r.rating DESC")
    List<Object[]> getGlobalRatingDistribution();
    
    @Query("SELECT COUNT(DISTINCT r.user) FROM Review r")
    long countDistinctUsers();
    
    @Query("SELECT COUNT(DISTINCT r.product) FROM Review r")
    long countDistinctProducts();
    
    @Query("SELECT r FROM Review r WHERE " +
           "LOWER(r.comment) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.user.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.user.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.product.title) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Review> searchReviews(@Param("query") String query);
    
    @Query("SELECT r FROM Review r WHERE " +
           "LOWER(r.comment) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.user.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.user.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.product.title) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Review> searchReviewsPagination(@Param("query") String query, Pageable pageable);
}