package com.FurnGallery.controller;

import com.FurnGallery.model.UserDtls;
import com.FurnGallery.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }
        model.addAttribute("user", user);
        return "user/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(UserDtls updatedUser, HttpSession session, RedirectAttributes redirectAttributes) {
        UserDtls sessionUser = (UserDtls) session.getAttribute("user");
        if (sessionUser == null) {
            return "redirect:/signin";
        }
        
        updatedUser.setId(sessionUser.getId());
        updatedUser.setEmail(sessionUser.getEmail()); // Email shouldn't be changed
        updatedUser.setRole(sessionUser.getRole());
        updatedUser.setPassword(sessionUser.getPassword()); // Keep existing password
        
        UserDtls savedUser = userService.updateUser(updatedUser);
        session.setAttribute("user", savedUser);
        
        redirectAttributes.addFlashAttribute("succMsg", "Profile updated successfully!");
        return "redirect:/user/profile";
    }

    @GetMapping("/change-password")
    public String changePasswordForm(HttpSession session, Model model) {
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }
        return "user/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        // Check if old password matches
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            redirectAttributes.addFlashAttribute("errorMsg", "Old password is incorrect!");
            return "redirect:/user/change-password";
        }

        // Check if new password and confirm password match
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMsg", "New password and confirm password do not match!");
            return "redirect:/user/change-password";
        }

        // Check password length
        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("errorMsg", "Password must be at least 6 characters long!");
            return "redirect:/user/change-password";
        }

        // Check if new password is different from old
        if (oldPassword.equals(newPassword)) {
            redirectAttributes.addFlashAttribute("errorMsg", "New password must be different from old password!");
            return "redirect:/user/change-password";
        }

        try {
            // Update password
            user.setPassword(passwordEncoder.encode(newPassword));
            UserDtls updatedUser = userService.updateUser(user);
            
            // Update session with new user details
            session.setAttribute("user", updatedUser);
            
            redirectAttributes.addFlashAttribute("succMsg", "Password changed successfully!");
            return "redirect:/user/profile";
            
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMsg", "Error changing password: " + e.getMessage());
            return "redirect:/user/change-password";
        }
    }
}