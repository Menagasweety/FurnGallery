package com.FurnGallery.controller;

import com.FurnGallery.model.Category;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.service.CategoryService;
import com.FurnGallery.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@ControllerAdvice
public class BaseController {

    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private WishlistService wishlistService;

    @ModelAttribute("allCategories")
    public List<Category> getAllCategories() {
        return categoryService.getAllActiveCategories();
    }
    
    @ModelAttribute("wishlistCount")
    public Long getWishlistCount(HttpSession session) {
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user != null) {
            Long count = wishlistService.getWishlistCount(user);
            // Also store in session for navbar to use
            session.setAttribute("wishlistCount", count);
            return count;
        }
        session.setAttribute("wishlistCount", 0L);
        return 0L;
    }
    
    @ModelAttribute("cartCount")
    public Integer getCartCount(HttpSession session) {
        Integer count = (Integer) session.getAttribute("cartCount");
        return count != null ? count : 0;
    }
}