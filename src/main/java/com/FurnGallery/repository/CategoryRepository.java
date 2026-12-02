package com.FurnGallery.repository;

import com.FurnGallery.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    
    Category findByName(String name);
    
    List<Category> findByIsActiveTrue();
    
    Boolean existsByName(String name);
    
    // NEW: Search categories by name (case insensitive)
    List<Category> findByNameContainingIgnoreCase(String name);
}