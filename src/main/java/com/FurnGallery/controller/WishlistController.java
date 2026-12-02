package com.FurnGallery.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.HashMap;
import java.util.Map;
	
import com.FurnGallery.model.Product;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.model.Wishlist;
import com.FurnGallery.service.ProductService;
import com.FurnGallery.service.WishlistService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {

    @Autowired
    private WishlistService wishlistService;

    @Autowired
    private ProductService productService;

    @GetMapping("/")
    public String viewWishlist(HttpSession session, Model model,
                               @RequestParam(defaultValue = "0") Integer pageNo,
                               @RequestParam(defaultValue = "10") Integer pageSize) {
        
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        Page<Wishlist> page = wishlistService.getUserWishlistPagination(user, pageNo, pageSize);
        
        model.addAttribute("wishlistItems", page.getContent());
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalItems", page.getTotalElements());
        model.addAttribute("wishlistCount", wishlistService.getWishlistCount(user));

        return "wishlist";
    }

    @PostMapping("/add/{productId}")
    @ResponseBody
    public java.util.Map<String, Object> addToWishlist(@PathVariable Integer productId,
                                                       HttpSession session) {
        
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            response.put("success", false);
            response.put("message", "Please login to add items to wishlist");
            response.put("loginRequired", true);
            return response;
        }

        Product product = productService.getProductById(productId);
        if (product == null) {
            response.put("success", false);
            response.put("message", "Product not found");
            return response;
        }

        try {
            if (wishlistService.isProductInWishlist(user, product)) {
                // Remove from wishlist if already exists
                wishlistService.removeFromWishlist(user, product);
                response.put("success", true);
                response.put("message", "Removed from wishlist");
                response.put("inWishlist", false);
            } else {
                // Add to wishlist
                wishlistService.addToWishlist(user, product);
                response.put("success", true);
                response.put("message", "Added to wishlist");
                response.put("inWishlist", true);
            }
            
            response.put("wishlistCount", wishlistService.getWishlistCount(user));
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }

        return response;
    }

    @PostMapping("/remove/{wishlistId}")
    public String removeFromWishlist(@PathVariable Integer wishlistId,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        try {
            wishlistService.removeFromWishlistById(wishlistId);
            redirectAttributes.addFlashAttribute("succMsg", "Item removed from wishlist");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error removing item: " + e.getMessage());
        }

        return "redirect:/wishlist/";
    }

    @PostMapping("/clear")
    public String clearWishlist(HttpSession session,
                                RedirectAttributes redirectAttributes) {
        
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        try {
            wishlistService.clearUserWishlist(user);
            redirectAttributes.addFlashAttribute("succMsg", "Wishlist cleared successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error clearing wishlist: " + e.getMessage());
        }

        return "redirect:/wishlist/";
    }

    @PostMapping("/move-to-cart/{wishlistId}")
    public String moveToCart(@PathVariable Integer wishlistId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        try {
            Wishlist wishlistItem = wishlistService.getUserWishlist(user).stream()
                    .filter(w -> w.getId().equals(wishlistId))
                    .findFirst()
                    .orElse(null);
            
            if (wishlistItem != null) {
                Product product = wishlistItem.getProduct();
                
                // ===== IMPORTANT FIX: Check stock before moving =====
                if (product.getStock() <= 0) {
                    redirectAttributes.addFlashAttribute("errorMsg", 
                        "Cannot move '" + product.getTitle() + "' to cart - Out of stock!");
                    return "redirect:/wishlist/";
                }
                
                // Get cart from session
                @SuppressWarnings("unchecked")
                Map<String, Object> cart = (Map<String, Object>) session.getAttribute("cart");
                if (cart == null) {
                    cart = new HashMap<>();
                }
                
                // Clean cart
                Map<String, Object> cleanCart = new HashMap<>();
                for (Map.Entry<String, Object> entry : cart.entrySet()) {
                    if (entry.getValue() instanceof Map) {
                        cleanCart.put(entry.getKey(), entry.getValue());
                    }
                }
                cart = cleanCart;
                
                // Create cart key
                Integer productId = product.getId();
                String cartKey = productId.toString();
                
                // Check current quantity in cart
                int currentQuantity = 0;
                Object existingObj = cart.get(cartKey);
                if (existingObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> existingItem = (Map<String, Object>) existingObj;
                    currentQuantity = (Integer) existingItem.get("quantity");
                }
                
                // Check if adding would exceed stock
                if (currentQuantity + 1 > product.getStock()) {
                    redirectAttributes.addFlashAttribute("errorMsg", 
                        "Cannot add more than available stock (" + product.getStock() + ") for " + product.getTitle());
                    return "redirect:/wishlist/";
                }
                
                // Add to cart
                if (existingObj instanceof Map) {
                    // Update existing item
                    @SuppressWarnings("unchecked")
                    Map<String, Object> existingItem = (Map<String, Object>) existingObj;
                    existingItem.put("quantity", currentQuantity + 1);
                } else {
                    // Create new item
                    Map<String, Object> newItem = new HashMap<>();
                    newItem.put("productId", productId);
                    newItem.put("quantity", 1);
                    cart.put(cartKey, newItem);
                }
                
                session.setAttribute("cart", cart);
                int totalItems = 0;
                for (Object value : cart.values()) {
                    if (value instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> item = (Map<String, Object>) value;
                        Object qtyObj = item.get("quantity");
                        if (qtyObj instanceof Number) {
                            totalItems += ((Number) qtyObj).intValue();
                        }
                    }
                }
                session.setAttribute("cartCount", totalItems);
                
                // Remove from wishlist
                wishlistService.removeFromWishlistById(wishlistId);
                
                redirectAttributes.addFlashAttribute("succMsg", 
                    "Item moved to cart successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Item not found in wishlist");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMsg", "Error: " + e.getMessage());
        }

        return "redirect:/wishlist/";
    }

    @GetMapping("/count")
    @ResponseBody
    public Map<String, Long> getWishlistCount(HttpSession session) {
        Map<String, Long> response = new HashMap<>();
        UserDtls user = (UserDtls) session.getAttribute("user");
        
        if (user != null) {
            response.put("count", wishlistService.getWishlistCount(user));
        } else {
            response.put("count", 0L);
        }
        
        return response;
    }
}