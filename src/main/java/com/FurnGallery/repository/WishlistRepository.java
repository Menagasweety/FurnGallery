package com.FurnGallery.repository;

import com.FurnGallery.model.Product;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.model.Wishlist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface WishlistRepository extends JpaRepository<Wishlist, Integer> {
    
    List<Wishlist> findByUserOrderByCreatedAtDesc(UserDtls user);
    
    Page<Wishlist> findByUserOrderByCreatedAtDesc(UserDtls user, Pageable pageable);
    
    Wishlist findByUserAndProduct(UserDtls user, Product product);
    
    boolean existsByUserAndProduct(UserDtls user, Product product);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM Wishlist w WHERE w.user = :user AND w.product = :product")
    void deleteByUserAndProduct(@Param("user") UserDtls user, @Param("product") Product product);
    
    @Modifying
    @Transactional
    void deleteByUser(UserDtls user);
    
    Long countByUser(UserDtls user);
}