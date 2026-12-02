package com.FurnGallery.service.impl;

import com.FurnGallery.model.Category;
import com.FurnGallery.repository.CategoryRepository;
import com.FurnGallery.service.CategoryService;
import com.FurnGallery.util.AppConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    private final String IMAGE_UPLOAD_DIR = AppConstant.IMAGE_UPLOAD_DIR;

    @Override
    public Category saveCategory(Category category, MultipartFile image) throws IOException {
        File uploadDir = new File(IMAGE_UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        if (image != null && !image.isEmpty()) {
            String imageName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
            Path imagePath = Paths.get(IMAGE_UPLOAD_DIR + imageName);
            Files.copy(image.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);
            category.setImageName(imageName);
        }

        return categoryRepository.save(category);
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public List<Category> getAllActiveCategories() {
        return categoryRepository.findByIsActiveTrue();
    }

    @Override
    public Category getCategoryById(Integer id) {
        return categoryRepository.findById(id).orElse(null);
    }

    @Override
    public Category getCategoryByName(String name) {
        return categoryRepository.findByName(name);
    }

    @Override
    public Category updateCategory(Category category, MultipartFile image) throws IOException {
        Category existingCategory = getCategoryById(category.getId());
        
        if (existingCategory == null) {
            throw new IOException("Category not found with id: " + category.getId());
        }

        System.out.println("=== UPDATING CATEGORY IN SERVICE ===");
        System.out.println("Before update - ID: " + existingCategory.getId() + 
                          ", Name: " + existingCategory.getName() + 
                          ", IsActive: " + existingCategory.getIsActive());
        
        // Update ALL fields
        existingCategory.setName(category.getName());
        
        // CRITICAL: Set isActive from the incoming category
        // If category.getIsActive() is null, keep existing value
        if (category.getIsActive() != null) {
            existingCategory.setIsActive(category.getIsActive());
        }
        
        System.out.println("After setting - IsActive from input: " + category.getIsActive());
        System.out.println("After setting - existingCategory.IsActive: " + existingCategory.getIsActive());

        // Update image if new one provided
        if (image != null && !image.isEmpty()) {
            if (existingCategory.getImageName() != null) {
                Path oldImagePath = Paths.get(IMAGE_UPLOAD_DIR + existingCategory.getImageName());
                Files.deleteIfExists(oldImagePath);
            }

            String imageName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
            Path imagePath = Paths.get(IMAGE_UPLOAD_DIR + imageName);
            Files.copy(image.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);
            existingCategory.setImageName(imageName);
        }

        Category savedCategory = categoryRepository.save(existingCategory);
        System.out.println("After save - IsActive: " + savedCategory.getIsActive());
        System.out.println("=========================");
        
        return savedCategory;
    }

    @Override
    public Boolean deleteCategory(Integer id) {
        Category category = getCategoryById(id);
        if (category != null) {
            if (category.getImageName() != null) {
                try {
                    Path imagePath = Paths.get(IMAGE_UPLOAD_DIR + category.getImageName());
                    Files.deleteIfExists(imagePath);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            categoryRepository.delete(category);
            return true;
        }
        return false;
    }

    @Override
    public Boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }
    
    @Override
    public List<Category> searchCategories(String query) {
        return categoryRepository.findByNameContainingIgnoreCase(query);
    }
}