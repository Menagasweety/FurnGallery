package com.FurnGallery.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.FurnGallery.model.Order;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.repository.OrderRepository;
import com.FurnGallery.repository.UserRepository;
import com.FurnGallery.service.UserService;
import com.FurnGallery.util.AppConstant;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private OrderRepository orderRepository;

    @Override
    public UserDtls saveUser(UserDtls user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(AppConstant.ROLE_USER);
        return userRepository.save(user);
    }

    @Override
    public UserDtls getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public UserDtls getUserById(Integer id) {
        Optional<UserDtls> user = userRepository.findById(id);
        return user.orElse(null);
    }

    @Override
    public List<UserDtls> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public UserDtls updateUser(UserDtls user) {
        UserDtls existingUser = userRepository.findById(user.getId()).orElse(null);
        if (existingUser != null) {
            // Preserve password if not changed
            if (user.getPassword() == null || user.getPassword().isEmpty()) {
                user.setPassword(existingUser.getPassword());
            }
            
            // ===== ROLE CHANGE LOGIC =====
            String oldRole = existingUser.getRole();
            String newRole = user.getRole();
            
            if (oldRole != null && newRole != null && !oldRole.equals(newRole)) {
                System.out.println("=== ROLE CHANGE DETECTED ===");
                System.out.println("User: " + user.getEmail());
                System.out.println("Old Role: " + oldRole);
                System.out.println("New Role: " + newRole);
                
                // If promoting to admin, ensure account is enabled and unlocked
                if (AppConstant.ROLE_ADMIN.equals(newRole)) {
                    user.setIsEnable(true);
                    user.setAccountNonLocked(true);
                    user.setFailedAttempt(0);
                    user.setLockTime(null);
                    System.out.println("User promoted to ADMIN - account automatically enabled and unlocked");
                }
                
                // If demoting from admin, log it
                if (AppConstant.ROLE_ADMIN.equals(oldRole) && !AppConstant.ROLE_ADMIN.equals(newRole)) {
                    System.out.println("User demoted from ADMIN to USER");
                }
            }
        }
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Integer id) {
        System.out.println("UserServiceImpl.deleteUser() called with id: " + id);
        try {
            Optional<UserDtls> userOptional = userRepository.findById(id);
            if (userOptional.isPresent()) {
                UserDtls user = userOptional.get();
                System.out.println("Found user: " + user.getEmail());
                
                // ===== PROTECT LAST ADMIN =====
                if (AppConstant.ROLE_ADMIN.equals(user.getRole())) {
                    long adminCount = userRepository.countByRole(AppConstant.ROLE_ADMIN);
                    System.out.println("Admin count before deletion: " + adminCount);
                    if (adminCount <= 1) {
                        throw new RuntimeException("Cannot delete the last admin user!");
                    }
                }
                
                List<Order> userOrders = orderRepository.findByUser(user);
                if (!userOrders.isEmpty()) {
                    System.out.println("User has " + userOrders.size() + " orders. Deleting orders first...");
                    
                    for (Order order : userOrders) {
                        orderRepository.delete(order);
                        System.out.println("Deleted order: " + order.getOrderId());
                    }
                }
                
                userRepository.deleteById(id);
                System.out.println("User deleted from database");
            } else {
                System.out.println("User not found in database with id: " + id);
            }
        } catch (Exception e) {
            System.out.println("Exception in deleteUser: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error deleting user: " + e.getMessage());
        }
    }

    @Override
    public Boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public void increaseFailedAttempt(UserDtls user) {
        // Don't increase failed attempts for admin users
        if (AppConstant.ROLE_ADMIN.equals(user.getRole())) {
            System.out.println("Admin user login attempt - not incrementing failed attempts");
            return;
        }
        
        int newFailedAttempt = user.getFailedAttempt() + 1;
        user.setFailedAttempt(newFailedAttempt);
        userRepository.save(user);
    }

    @Override
    public void userAccountLock(UserDtls user) {
        // Never lock admin accounts
        if (AppConstant.ROLE_ADMIN.equals(user.getRole())) {
            System.out.println("Attempted to lock admin account - operation prevented");
            return;
        }
        
        user.setAccountNonLocked(false);
        user.setLockTime(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    public boolean unlockAccountTimeExpired(UserDtls user) {
        // Admin accounts are never locked, so no need to unlock
        if (AppConstant.ROLE_ADMIN.equals(user.getRole())) {
            return true;
        }
        
        if (user.getLockTime() == null) {
            return true;
        }
        
        long lockTimeInMillis = user.getLockTime().toEpochSecond(java.time.ZoneOffset.UTC) * 1000;
        long currentTimeInMillis = System.currentTimeMillis();

        if (currentTimeInMillis - lockTimeInMillis > AppConstant.UNLOCK_DURATION_TIME) {
            user.setAccountNonLocked(true);
            user.setFailedAttempt(0);
            user.setLockTime(null);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    @Override
    public void resetAttempt(String email) {
        UserDtls user = userRepository.findByEmail(email);
        if (user != null) {
            // Don't reset attempts for admin (they never have failed attempts tracked)
            if (!AppConstant.ROLE_ADMIN.equals(user.getRole())) {
                user.setFailedAttempt(0);
                userRepository.save(user);
            }
        }
    }
    
    // Search users by name, email, or mobile
    @Override
    public List<UserDtls> searchUsers(String query) {
        return userRepository.searchUsers(query);
    }
    
    // Method to check if user is admin
    @Override
    public boolean isAdmin(UserDtls user) {
        return user != null && AppConstant.ROLE_ADMIN.equals(user.getRole());
    }
    @Override
    public long countAdmins() {
        return userRepository.countByRole(AppConstant.ROLE_ADMIN);
    }
}