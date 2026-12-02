package com.FurnGallery.service.impl;

import com.FurnGallery.model.Product;
import com.FurnGallery.repository.ProductRepository;
import com.FurnGallery.service.ProductService;
import com.FurnGallery.util.AppConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    private final String IMAGE_UPLOAD_DIR = AppConstant.IMAGE_UPLOAD_DIR;
    private final String MODEL_UPLOAD_DIR = AppConstant.MODEL_UPLOAD_DIR;

    @Override
    public Product saveProduct(Product product, MultipartFile image, MultipartFile model3d) throws IOException {
        File imageDir = new File(IMAGE_UPLOAD_DIR);
        File modelDir = new File(MODEL_UPLOAD_DIR);

        if (!imageDir.exists()) imageDir.mkdirs();
        if (!modelDir.exists()) modelDir.mkdirs();

        if (image != null && !image.isEmpty()) {
            String imageName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
            Path imagePath = Paths.get(IMAGE_UPLOAD_DIR + imageName);
            Files.copy(image.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);
            product.setImageName(imageName);
        }

        if (model3d != null && !model3d.isEmpty()) {
            String originalFilename = model3d.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));

            if (!extension.equalsIgnoreCase(".glb") && !extension.equalsIgnoreCase(".gltf")) {
                throw new IOException("Only .glb and .gltf files are allowed!");
            }

            String modelName = UUID.randomUUID().toString() + "_" + originalFilename;
            Path modelPath = Paths.get(MODEL_UPLOAD_DIR + modelName);
            Files.copy(model3d.getInputStream(), modelPath, StandardCopyOption.REPLACE_EXISTING);
            product.setModel3dUrl("/models/" + modelName);
            product.setHas3DModel(true);
        }

        if (product.getDimensions() != null && !product.getDimensions().isEmpty()) {
            product.setHasDimensions(true);
        }

        if (product.getSizes() != null && !product.getSizes().isEmpty()) {
            product.setHasSizes(true);
        }

        return productRepository.save(product);
    }

    @Override
    public List<Product> getAllActiveProducts() {
        return productRepository.findByIsActiveTrue();
    }

    @Override
    public Page<Product> getAllActiveProductsPagination(Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "id"));
        return productRepository.findByIsActiveTrue(pageable);
    }

    @Override
    public Page<Product> getProductsByCategoryPagination(String category, Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "id"));
        return productRepository.findByCategoryPagination(category, pageable);
    }

    @Override
    public Product getProductById(Integer id) {
        Optional<Product> product = productRepository.findById(id);
        return product.orElse(null);
    }

    @Override
    public Product updateProduct(Product product, MultipartFile image, MultipartFile model3d) throws IOException {
        Product existingProduct = getProductById(product.getId());

        existingProduct.setTitle(product.getTitle());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setStock(product.getStock());
        existingProduct.setIsActive(product.getIsActive());
        existingProduct.setShippingCharge(product.getShippingCharge());

        if (image != null && !image.isEmpty()) {
            if (existingProduct.getImageName() != null) {
                Path oldImagePath = Paths.get(IMAGE_UPLOAD_DIR + existingProduct.getImageName());
                Files.deleteIfExists(oldImagePath);
            }

            String imageName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
            Path imagePath = Paths.get(IMAGE_UPLOAD_DIR + imageName);
            Files.copy(image.getInputStream(), imagePath, StandardCopyOption.REPLACE_EXISTING);
            existingProduct.setImageName(imageName);
        }

        if (model3d != null && !model3d.isEmpty()) {
            if (existingProduct.getModel3dUrl() != null) {
                String oldModelName = existingProduct.getModel3dUrl().replace("/models/", "");
                Path oldModelPath = Paths.get(MODEL_UPLOAD_DIR + oldModelName);
                Files.deleteIfExists(oldModelPath);
            }

            String modelName = UUID.randomUUID().toString() + "_" + model3d.getOriginalFilename();
            Path modelPath = Paths.get(MODEL_UPLOAD_DIR + modelName);
            Files.copy(model3d.getInputStream(), modelPath, StandardCopyOption.REPLACE_EXISTING);
            existingProduct.setModel3dUrl("/models/" + modelName);
            existingProduct.setHas3DModel(true);
        }

        existingProduct.setDimensions(product.getDimensions());
        existingProduct.setHasDimensions(product.getDimensions() != null && !product.getDimensions().isEmpty());
        existingProduct.setSizes(product.getSizes());
        existingProduct.setHasSizes(product.getSizes() != null && !product.getSizes().isEmpty());

        return productRepository.save(existingProduct);
    }

    @Override
    public Boolean deleteProduct(Integer id) {
        Product product = getProductById(id);

        if (product != null) {
            // SOFT DELETE ONLY
            // Do NOT physically delete product or files because old orders depend on this record
            product.setIsActive(false);
            product.setStock(0);

            productRepository.save(product);
            return true;
        }

        return false;
    }

    @Override
    public List<Product> searchProduct(String query) {
        return productRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query);
    }

    @Override
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findActiveProductsByCategory(category);
    }

    @Override
    public List<Product> getProductsWith3DModel() {
        return productRepository.findProductsWith3DModel();
    }

    @Override
    public Page<Product> getLatestProducts(Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize);
        return productRepository.findLatestProducts(pageable);
    }

    @Override
    public byte[] getModelFile(String fileName) throws IOException {
        Path modelPath = Paths.get(MODEL_UPLOAD_DIR + fileName);
        return Files.readAllBytes(modelPath);
    }

    @Override
    public List<String> getAllCategories() {
        return productRepository.findAllCategories();
    }

    @Override
    public List<Product> searchProducts(String query) {
        return productRepository.searchByTitleOrCategory(query);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    @Override
    public Boolean restoreProduct(Integer id) {
        Product product = getProductById(id);

        if (product != null) {
            product.setIsActive(true);
            productRepository.save(product);
            return true;
        }

        return false;
    }
    @Override
    public List<Product> getProductsByCategoryNameExact(String category) {
        System.out.println("🔍 Searching for products with category: '" + category + "'");
        List<Product> products = productRepository.findByCategory(category);
        System.out.println("📦 Found " + products.size() + " products");
        for (Product p : products) {
            System.out.println("  - " + p.getTitle() + " | Category: '" + p.getCategory() + "'");
        }
        return products;
    }
}