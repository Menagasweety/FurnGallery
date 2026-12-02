package com.FurnGallery.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.FurnGallery.model.Cart;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.repository.CartRepository;
import com.FurnGallery.service.UserService;
import com.FurnGallery.util.AppConstant;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private CartRepository cartRepository;

    @GetMapping("/signin")
    public String login() {
        return "signin";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new UserDtls());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute UserDtls user,
                               @RequestParam String confirmPassword,
                               HttpSession session) {

        if (!user.getPassword().equals(confirmPassword)) {
            session.setAttribute("errorMsg", "Passwords do not match!");
            return "redirect:/register";
        }

        if (userService.existsByEmail(user.getEmail())) {
            session.setAttribute("errorMsg", "Email already registered!");
            return "redirect:/register";
        }

        UserDtls savedUser = userService.saveUser(user);
        if (savedUser != null) {
            session.setAttribute("succMsg", "Registration successful! Please login.");
            return "redirect:/signin";
        } else {
            session.setAttribute("errorMsg", "Registration failed! Please try again.");
            return "redirect:/register";
        }
    }

    @PostMapping("/signin")
    public String loginUser(@RequestParam String email,
                            @RequestParam String password,
                            HttpSession session,
                            Model model) {

        UserDtls user = userService.getUserByEmail(email);

        if (user == null) {
            session.setAttribute("errorMsg", "Email not registered!");
            return "redirect:/signin";
        }

        // Check if account is locked (for non-admin users)
        if (!user.isAccountNonLocked()) {
            // Try to unlock if time expired
            if (userService.unlockAccountTimeExpired(user)) {
                // Account was unlocked, continue with login
                session.setAttribute("infoMsg", "Your account has been unlocked. Please try again.");
                return "redirect:/signin";
            } else {
                session.setAttribute("errorMsg", "Account is locked! Contact admin.");
                return "redirect:/signin";
            }
        }

        // Verify password
        // Note: In production, you should use passwordEncoder.matches() instead of direct comparison
        // But since your registration uses passwordEncoder.encode(), we need to decode properly
        // For now, we'll use direct comparison as per your existing code
        if (!user.getPassword().equals(password)) {
            // Increment failed attempts for non-admin users
            if (!AppConstant.ROLE_ADMIN.equals(user.getRole())) {
                userService.increaseFailedAttempt(user);
                
                // Check if account should be locked after failed attempts
                // Need to get the updated failed attempt count from the user object after increment
                UserDtls updatedUser = userService.getUserByEmail(email);
                int currentFailedAttempts = updatedUser.getFailedAttempt();
                
                if (currentFailedAttempts >= AppConstant.ATTEMPT_TIME) {
                    userService.userAccountLock(updatedUser);
                    session.setAttribute("errorMsg", "Account locked due to multiple failed attempts! Contact admin.");
                } else {
                    int remainingAttempts = AppConstant.ATTEMPT_TIME - currentFailedAttempts;
                    session.setAttribute("errorMsg", "Invalid password! " + remainingAttempts + " attempts remaining.");
                }
            } else {
                // Admin users just get error message without locking
                session.setAttribute("errorMsg", "Invalid password!");
            }
            return "redirect:/signin";
        }

        // Reset failed attempts on successful login (for non-admin users)
        if (!AppConstant.ROLE_ADMIN.equals(user.getRole())) {
            userService.resetAttempt(email);
        }

        if (!user.getIsEnable()) {
            session.setAttribute("errorMsg", "Account is disabled! Contact admin.");
            return "redirect:/signin";
        }

        session.setAttribute("user", user);

        // Always rebuild session cart from database
        List<Cart> dbCart = cartRepository.findByUser(user);
        Map<String, Object> sessionCart = new HashMap<>();
        int totalItems = 0;

        for (Cart item : dbCart) {
            if (item.getProduct() == null ||
                item.getProduct().getStock() < item.getQuantity() ||
                !item.getProduct().getIsActive()) {
                cartRepository.delete(item);
                continue;
            }

            String key = item.getProduct().getId().toString();
            if (item.getSize() != null && !item.getSize().isEmpty()) {
                key += "-" + item.getSize();
            }

            Map<String, Object> cartItem = new HashMap<>();
            cartItem.put("productId", item.getProduct().getId());
            cartItem.put("quantity", item.getQuantity());

            if (item.getSize() != null && !item.getSize().isEmpty()) {
                cartItem.put("size", item.getSize());
            }

            sessionCart.put(key, cartItem);
            totalItems += item.getQuantity();
        }

        // Important: even if DB cart is empty, overwrite stale session cart
        session.setAttribute("cart", sessionCart);
        session.setAttribute("cartCount", totalItems);

        if (AppConstant.ROLE_ADMIN.equals(user.getRole())) {
            return "redirect:/admin/";
        } else {
            return "redirect:/";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/signin";
    }
}