package com.FurnGallery.service;

import com.FurnGallery.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ProductService {
    
    Product saveProduct(Product product, MultipartFile image, MultipartFile model3d) throws IOException;
    
    List<Product> getAllActiveProducts();
    
    Page<Product> getAllActiveProductsPagination(Integer pageNo, Integer pageSize);
    
    Page<Product> getProductsByCategoryPagination(String category, Integer pageNo, Integer pageSize);
    
    Product getProductById(Integer id);
    
    Product updateProduct(Product product, MultipartFile image, MultipartFile model3d) throws IOException;
    
    Boolean deleteProduct(Integer id);
    
    List<Product> searchProduct(String query);
    
    List<Product> getProductsByCategory(String category);
    
    List<Product> getProductsWith3DModel();
    
    Page<Product> getLatestProducts(Integer pageNo, Integer pageSize);
    
    byte[] getModelFile(String fileName) throws IOException;
    
    List<String> getAllCategories();
    
    List<Product> searchProducts(String query);
    
    List<Product> getAllProducts();
    
    Boolean restoreProduct(Integer id);
    
    // ADD THIS METHOD - FIXES THE ERROR
    List<Product> getProductsByCategoryNameExact(String category);
}