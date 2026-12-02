package com.FurnGallery.repository;

import com.FurnGallery.model.Cart;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    
    List<Cart> findByUser(UserDtls user);
    
    Optional<Cart> findByUserAndProduct(UserDtls user, Product product);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM Cart c WHERE c.user = :user AND c.product = :product")
    void deleteByUserAndProduct(UserDtls user, Product product);
    
    @Modifying
    @Transactional
    void deleteByUser(UserDtls user);
    
    @Query("SELECT c FROM Cart c WHERE c.user = :user AND c.product.isActive = true")
    List<Cart> findActiveCartItems(UserDtls user);
}