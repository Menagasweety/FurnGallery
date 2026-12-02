package com.FurnGallery.service;

import com.FurnGallery.model.UserDtls;
import java.util.List;

public interface UserService {
    
    UserDtls saveUser(UserDtls user);
    
    UserDtls getUserByEmail(String email);
    
    UserDtls getUserById(Integer id);
    
    List<UserDtls> getAllUsers();
    
    UserDtls updateUser(UserDtls user);
    
    void deleteUser(Integer id);
    
    Boolean existsByEmail(String email);
    
    void increaseFailedAttempt(UserDtls user);
    
    void userAccountLock(UserDtls user);
    
    boolean unlockAccountTimeExpired(UserDtls user);
    
    void resetAttempt(String email);
    
    // Search users by name, email, or mobile
    List<UserDtls> searchUsers(String query);
    
    boolean isAdmin(UserDtls user);
    
    // ADD THIS METHOD:
    long countAdmins();
}