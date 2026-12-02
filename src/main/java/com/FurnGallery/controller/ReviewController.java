package com.FurnGallery.controller;

import com.FurnGallery.model.Product;
import com.FurnGallery.model.Review;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.service.ProductService;
import com.FurnGallery.service.ReviewService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private ProductService productService;

    @PostMapping("/add/{productId}")
    public String addReview(@PathVariable Integer productId,
                           @RequestParam Integer rating,
                           @RequestParam String comment,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        Product product = productService.getProductById(productId);
        if (product == null) {
            return "redirect:/products";
        }

        try {
            reviewService.addReview(user, product, rating, comment);
            redirectAttributes.addFlashAttribute("succMsg", "Review added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }

        return "redirect:/product/" + productId;
    }

    @PostMapping("/update/{reviewId}")
    public String updateReview(@PathVariable Integer reviewId,
                              @RequestParam Integer rating,
                              @RequestParam String comment,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        try {
            Review review = reviewService.updateReview(reviewId, rating, comment);
            redirectAttributes.addFlashAttribute("succMsg", "Review updated successfully!");
            return "redirect:/product/" + review.getProduct().getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/products";
        }
    }

    @GetMapping("/delete/{reviewId}")
    public String deleteReview(@PathVariable Integer reviewId,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        try {
            // Get product id before deleting
            Review review = reviewService.getUserReviewForProduct(user, null); // Need to modify
            Integer productId = review.getProduct().getId();
            
            reviewService.deleteReview(reviewId);
            redirectAttributes.addFlashAttribute("succMsg", "Review deleted successfully!");
            return "redirect:/product/" + productId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/products";
        }
    }

    @GetMapping("/user")
    public String userReviews(HttpSession session, Model model) {
        
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        model.addAttribute("reviews", reviewService.getUserReviews(user));
        
        return "user/reviews";
    }
}