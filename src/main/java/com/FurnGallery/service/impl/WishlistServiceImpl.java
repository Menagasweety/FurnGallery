package com.FurnGallery.service.impl;

import com.FurnGallery.model.Product;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.model.Wishlist;
import com.FurnGallery.repository.WishlistRepository;
import com.FurnGallery.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WishlistServiceImpl implements WishlistService {

    @Autowired
    private WishlistRepository wishlistRepository;

    @Override
    @Transactional
    public Wishlist addToWishlist(UserDtls user, Product product) {
        // Check if already in wishlist
        if (isProductInWishlist(user, product)) {
            throw new RuntimeException("Product already in wishlist");
        }
        
        Wishlist wishlist = new Wishlist();
        wishlist.setUser(user);
        wishlist.setProduct(product);
        
        return wishlistRepository.save(wishlist);
    }

    @Override
    @Transactional
    public void removeFromWishlist(UserDtls user, Product product) {
        wishlistRepository.deleteByUserAndProduct(user, product);
    }

    @Override
    @Transactional
    public void removeFromWishlistById(Integer wishlistId) {
        wishlistRepository.deleteById(wishlistId);
    }

    @Override
    @Transactional
    public void clearUserWishlist(UserDtls user) {
        wishlistRepository.deleteByUser(user);
    }

    @Override
    public List<Wishlist> getUserWishlist(UserDtls user) {
        return wishlistRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Override
    public Page<Wishlist> getUserWishlistPagination(UserDtls user, Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return wishlistRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }

    @Override
    public boolean isProductInWishlist(UserDtls user, Product product) {
        return wishlistRepository.existsByUserAndProduct(user, product);
    }

    @Override
    public Wishlist getWishlistItem(UserDtls user, Product product) {
        return wishlistRepository.findByUserAndProduct(user, product);
    }

    @Override
    public Long getWishlistCount(UserDtls user) {
        return wishlistRepository.countByUser(user);
    }
}