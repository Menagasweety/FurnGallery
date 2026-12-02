package com.FurnGallery.repository;

import com.FurnGallery.model.UserDtls;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface UserRepository extends JpaRepository<UserDtls, Integer> {
    
    UserDtls findByEmail(String email);
    
    @Query("SELECT u FROM UserDtls u WHERE u.email = :email")
    UserDtls getUserByEmail(@Param("email") String email);
    
    Boolean existsByEmail(String email);
    
    // Search users by name, email, or mobile
    @Query("SELECT u FROM UserDtls u WHERE LOWER(u.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%')) OR u.mobileNumber LIKE CONCAT('%', :query, '%')")
    List<UserDtls> searchUsers(@Param("query") String query);
    
    // NEW: Count users by role (to prevent deleting last admin)
    @Query("SELECT COUNT(u) FROM UserDtls u WHERE u.role = :role")
    long countByRole(@Param("role") String role);
}