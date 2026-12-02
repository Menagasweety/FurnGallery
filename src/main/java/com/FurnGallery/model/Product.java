package com.FurnGallery.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private String title;
    
    @Column(length = 2000)
    private String description;
    
    private String category;
    private Double price;
    private Integer stock;
    private String imageName;
    private String model3dUrl;
    private String textureUrl;
    
    private Boolean isActive = true;
    private Boolean has3DModel = false;
    
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category categoryObj;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    private String sizes; // e.g., "S,M,L,XL" or "Small,Medium,Large"
    private boolean hasSizes = false;
    
    private String dimensions; // e.g., "120x60x75 cm"
    private boolean hasDimensions = false;
    
    // NEW FIELD: Shipping charge per product
    @Column(name = "shipping_charge", nullable = false)
    private Double shippingCharge = 0.0; // Default 0 for free shipping
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Constructors
    public Product() {}
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    
    public String getImageName() { return imageName; }
    public void setImageName(String imageName) { this.imageName = imageName; }
    
    public String getModel3dUrl() { return model3dUrl; }
    public void setModel3dUrl(String model3dUrl) { this.model3dUrl = model3dUrl; }
    
    public String getTextureUrl() { return textureUrl; }
    public void setTextureUrl(String textureUrl) { this.textureUrl = textureUrl; }
    
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    
    public Boolean getHas3DModel() { return has3DModel; }
    public void setHas3DModel(Boolean has3DModel) { this.has3DModel = has3DModel; }
    
    public Category getCategoryObj() { return categoryObj; }
    public void setCategoryObj(Category categoryObj) { this.categoryObj = categoryObj; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getSizes() {
        return sizes;
    }

    public void setSizes(String sizes) {
        this.sizes = sizes;
        this.hasSizes = (sizes != null && !sizes.isEmpty());
    }

    public boolean isHasSizes() {
        return hasSizes;
    }

    public void setHasSizes(boolean hasSizes) {
        this.hasSizes = hasSizes;
    }
    
    public String getDimensions() {
        return dimensions;
    }

    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
        this.hasDimensions = (dimensions != null && !dimensions.isEmpty());
    }

    public boolean isHasDimensions() {
        return hasDimensions;
    }

    public void setHasDimensions(boolean hasDimensions) {
        this.hasDimensions = hasDimensions;
    }
    
    // NEW Getter and Setter for shippingCharge
    public Double getShippingCharge() {
        return shippingCharge;
    }
    
    public void setShippingCharge(Double shippingCharge) {
        this.shippingCharge = shippingCharge;
    }
}