package com.FurnGallery.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.FurnGallery.model.Category;
import com.FurnGallery.model.Product;
import com.FurnGallery.model.Review;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.model.Wishlist;
import com.FurnGallery.service.CategoryService;
import com.FurnGallery.service.ProductService;
import com.FurnGallery.service.ReviewService;
import com.FurnGallery.service.WishlistService;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private ReviewService reviewService;
    
    @Autowired
    private WishlistService wishlistService;

    @GetMapping("/")
    public String index(Model model, HttpSession session) {
        try {
            // Get latest 8 products
            Page<Product> latestProductsPage = productService.getLatestProducts(0, 8);
            List<Product> latestProducts = latestProductsPage.getContent();
            
            // Get products with 3D models (limit to 6)
            List<Product> featured3DProducts = productService.getProductsWith3DModel();
            if (featured3DProducts != null && featured3DProducts.size() > 6) {
                featured3DProducts = featured3DProducts.subList(0, 6);
            }
            
            // Get categories
            List<Category> categories = categoryService.getAllActiveCategories();
            if (categories == null) {
                categories = new ArrayList<>();
            }
            
            if (categories.size() > 4) {
                categories = categories.subList(0, 4);
            }
            
            // Update cart and wishlist counts in session
            updateCountsInSession(session);
            
            model.addAttribute("latestProducts", latestProducts);
            model.addAttribute("featured3DProducts", featured3DProducts != null ? featured3DProducts : new ArrayList<>());
            model.addAttribute("categories", categories);
            
        } catch (Exception e) {
            System.err.println("Error in index: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("latestProducts", new ArrayList<>());
            model.addAttribute("featured3DProducts", new ArrayList<>());
            model.addAttribute("categories", new ArrayList<>());
        }
        
        return "index";
    }

    @GetMapping("/products")
    public String products(@RequestParam(defaultValue = "0") Integer pageNo,
                          @RequestParam(defaultValue = "12") Integer pageSize,
                          @RequestParam(required = false) String category,
                          Model model, HttpSession session) {
        
        Page<Product> page = null;
        
        try {
            if (category != null && !category.trim().isEmpty()) {
                // Clean the category name
                category = category.trim();
                
                System.out.println("🔍 Filtering by category: '" + category + "'");
                
                // Get products by category
                page = productService.getProductsByCategoryPagination(category, pageNo, pageSize);
                
                System.out.println("📦 Found " + (page != null ? page.getTotalElements() : 0) + " products");
                
                model.addAttribute("selectedCategory", category);
                
                // If no products found, try exact match
                if (page != null && page.getTotalElements() == 0) {
                    System.out.println("⚠️ No products found, trying exact match...");
                    List<Product> exactProducts = productService.getProductsByCategoryNameExact(category);
                    System.out.println("📦 Exact match found: " + exactProducts.size() + " products");
                    
                    if (!exactProducts.isEmpty()) {
                        // Create a manual page from the list
                        int start = pageNo * pageSize;
                        int end = Math.min(start + pageSize, exactProducts.size());
                        List<Product> pagedList = exactProducts.subList(start, end);
                        
                        // Use PageImpl to create a Page object
                        page = new PageImpl<>(pagedList, PageRequest.of(pageNo, pageSize), exactProducts.size());
                    }
                }
            } else {
                page = productService.getAllActiveProductsPagination(pageNo, pageSize);
            }
            
            // Get categories for sidebar
            List<Category> categories = categoryService.getAllActiveCategories();
            if (categories == null) {
                categories = new ArrayList<>();
            }
            
            // Log categories for debugging
            System.out.println("📋 Active Categories Count: " + categories.size());
            for (Category cat : categories) {
                System.out.println("  - '" + cat.getName() + "' (ID: " + cat.getId() + ")");
            }
            
            // Update counts in session
            updateCountsInSession(session);
            
            // Check wishlist status for each product
            UserDtls user = (UserDtls) session.getAttribute("user");
            Map<Integer, Boolean> wishlistStatus = new HashMap<>();
            
            if (page != null && page.getContent() != null) {
                if (user != null) {
                    List<Wishlist> userWishlist = wishlistService.getUserWishlist(user);
                    for (Product product : page.getContent()) {
                        boolean inWishlist = userWishlist.stream()
                            .anyMatch(w -> w.getProduct().getId().equals(product.getId()));
                        wishlistStatus.put(product.getId(), inWishlist);
                    }
                } else {
                    for (Product product : page.getContent()) {
                        wishlistStatus.put(product.getId(), false);
                    }
                }
            }
            
            model.addAttribute("products", page != null ? page.getContent() : new ArrayList<>());
            model.addAttribute("categories", categories);
            model.addAttribute("currentPage", pageNo);
            model.addAttribute("totalPages", page != null ? page.getTotalPages() : 0);
            model.addAttribute("totalItems", page != null ? page.getTotalElements() : 0);
            model.addAttribute("wishlistStatus", wishlistStatus);
            
        } catch (Exception e) {
            System.err.println("Error in products: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("products", new ArrayList<>());
            model.addAttribute("categories", new ArrayList<>());
            model.addAttribute("errorMsg", "Error loading products: " + e.getMessage());
        }
        
        return "products";
    }

    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Integer id, Model model, HttpSession session) {
        try {
            Product product = productService.getProductById(id);
            if (product == null || !product.getIsActive()) {
                return "redirect:/products";
            }
            
            // Update counts in session
            updateCountsInSession(session);
            
            List<Product> relatedProducts = productService.getProductsByCategory(product.getCategory());
            if (relatedProducts == null) {
                relatedProducts = new ArrayList<>();
            }
            relatedProducts = relatedProducts.stream()
                    .filter(p -> !p.getId().equals(id))
                    .limit(4)
                    .collect(Collectors.toList());
            
            UserDtls user = (UserDtls) session.getAttribute("user");
            model.addAttribute("user", user);
            
            Review userReview = null;
            boolean hasUserReviewed = false;
            boolean isInWishlist = false;
            
            if (user != null) {
                userReview = reviewService.getUserReviewForProduct(user, product);
                hasUserReviewed = (userReview != null);
                isInWishlist = wishlistService.isProductInWishlist(user, product);
            }
            
            List<Review> reviews = reviewService.getProductReviews(product);
            if (reviews == null) {
                reviews = new ArrayList<>();
            }
            
            model.addAttribute("product", product);
            model.addAttribute("relatedProducts", relatedProducts);
            model.addAttribute("reviews", reviews);
            model.addAttribute("avgRating", reviewService.getAverageRating(product));
            model.addAttribute("reviewCount", reviewService.getReviewCount(product));
            model.addAttribute("ratingDistribution", reviewService.getRatingDistribution(product));
            model.addAttribute("userReview", userReview);
            model.addAttribute("hasUserReviewed", hasUserReviewed);
            model.addAttribute("isInWishlist", isInWishlist);
            
        } catch (Exception e) {
            System.err.println("Error in productDetail: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/products";
        }
        
        return "product-detail";
    }

    @GetMapping("/products/3d")
    public String products3D(Model model, HttpSession session) {
        try {
            updateCountsInSession(session);
            List<Product> products3D = productService.getProductsWith3DModel();
            model.addAttribute("products", products3D != null ? products3D : new ArrayList<>());
        } catch (Exception e) {
            System.err.println("Error in products3D: " + e.getMessage());
            model.addAttribute("products", new ArrayList<>());
        }
        return "products-3d";
    }

    @GetMapping("/search")
    public String searchProducts(@RequestParam String query, Model model, HttpSession session) {
        try {
            updateCountsInSession(session);
            List<Product> searchResults = productService.searchProduct(query);
            model.addAttribute("products", searchResults != null ? searchResults : new ArrayList<>());
            model.addAttribute("searchQuery", query);
        } catch (Exception e) {
            System.err.println("Error in search: " + e.getMessage());
            model.addAttribute("products", new ArrayList<>());
        }
        return "search-results";
    }
    
    // Helper method to update cart and wishlist counts in session
    private void updateCountsInSession(HttpSession session) {
        try {
            UserDtls user = (UserDtls) session.getAttribute("user");
            
            if (user != null) {
                Long wishlistCount = wishlistService.getWishlistCount(user);
                session.setAttribute("wishlistCount", wishlistCount != null ? wishlistCount : 0L);
            } else {
                session.setAttribute("wishlistCount", 0L);
            }
            
            Object cartCount = session.getAttribute("cartCount");
            if (cartCount == null) {
                session.setAttribute("cartCount", 0);
            }
        } catch (Exception e) {
            System.err.println("Error updating counts: " + e.getMessage());
        }
    }
    
}