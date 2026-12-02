package com.FurnGallery.service;

import com.FurnGallery.model.Product;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.model.Wishlist;
import org.springframework.data.domain.Page;

import java.util.List;

public interface WishlistService {
    
    Wishlist addToWishlist(UserDtls user, Product product);
    
    void removeFromWishlist(UserDtls user, Product product);
    
    void removeFromWishlistById(Integer wishlistId);
    
    void clearUserWishlist(UserDtls user);
    
    List<Wishlist> getUserWishlist(UserDtls user);
    
    Page<Wishlist> getUserWishlistPagination(UserDtls user, Integer pageNo, Integer pageSize);
    
    boolean isProductInWishlist(UserDtls user, Product product);
    
    Wishlist getWishlistItem(UserDtls user, Product product);
    
    Long getWishlistCount(UserDtls user);
}