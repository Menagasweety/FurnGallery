package com.FurnGallery.repository;

import com.FurnGallery.model.ShippingSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ShippingSettingsRepository extends JpaRepository<ShippingSettings, Long> {
    
    @Query("SELECT s FROM ShippingSettings s ORDER BY s.id DESC LIMIT 1")
    ShippingSettings findLatestSettings();
}