package com.FurnGallery.repository;

import com.FurnGallery.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Integer> {
    
    // Find all active products
    List<Product> findByIsActiveTrue();
    
    // Pagination for active products
    Page<Product> findByIsActiveTrue(Pageable pageable);
    
    // Find products by category
    List<Product> findByCategory(String category);
    
    // Search products by title or description
    List<Product> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
    
    // NEW: Search by title or category
    @Query("SELECT p FROM Product p WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(p.category) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Product> searchByTitleOrCategory(@Param("query") String query);
    
    // Find active products by category
    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.isActive = true")
    List<Product> findActiveProductsByCategory(@Param("category") String category);
    
    // Get all distinct categories
    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.isActive = true")
    List<String> findAllCategories();
    
    // Find products with 3D models
    @Query("SELECT p FROM Product p WHERE p.has3DModel = true AND p.isActive = true")
    List<Product> findProductsWith3DModel();
    
    // Find latest products
    @Query("SELECT p FROM Product p WHERE p.isActive = true ORDER BY p.createdAt DESC")
    Page<Product> findLatestProducts(Pageable pageable);
    
    // Find by category with pagination
    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.isActive = true")
    Page<Product> findByCategoryPagination(@Param("category") String category, Pageable pageable);
}