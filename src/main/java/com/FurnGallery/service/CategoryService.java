package com.FurnGallery.service;

import com.FurnGallery.model.Category;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface CategoryService {
    
    Category saveCategory(Category category, MultipartFile image) throws IOException;
    
    List<Category> getAllCategories();
    
    List<Category> getAllActiveCategories();
    
    Category getCategoryById(Integer id);
    
    Category getCategoryByName(String name);
    
    Category updateCategory(Category category, MultipartFile image) throws IOException;
    
    Boolean deleteCategory(Integer id);
    
    Boolean existsByName(String name);
    
    // NEW: Search categories by name
    List<Category> searchCategories(String query);
}