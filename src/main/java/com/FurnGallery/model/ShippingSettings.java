package com.FurnGallery.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipping_settings")
public class ShippingSettings {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "free_shipping_threshold")
    private Double freeShippingThreshold = 500.0;
    
    @Column(name = "standard_shipping_charge")
    private Double standardShippingCharge = 50.0;
    
    @Column(name = "express_shipping_charge")
    private Double expressShippingCharge = 100.0;
    
    @Column(name = "international_shipping_charge")
    private Double internationalShippingCharge = 500.0;
    
    @Column(name = "updated_by")
    private String updatedBy;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PreUpdate
    @PrePersist
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Double getFreeShippingThreshold() { return freeShippingThreshold; }
    public void setFreeShippingThreshold(Double freeShippingThreshold) { 
        this.freeShippingThreshold = freeShippingThreshold; 
    }
    
    public Double getStandardShippingCharge() { return standardShippingCharge; }
    public void setStandardShippingCharge(Double standardShippingCharge) { 
        this.standardShippingCharge = standardShippingCharge; 
    }
    
    public Double getExpressShippingCharge() { return expressShippingCharge; }
    public void setExpressShippingCharge(Double expressShippingCharge) { 
        this.expressShippingCharge = expressShippingCharge; 
    }
    
    public Double getInternationalShippingCharge() { return internationalShippingCharge; }
    public void setInternationalShippingCharge(Double internationalShippingCharge) { 
        this.internationalShippingCharge = internationalShippingCharge; 
    }
    
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}