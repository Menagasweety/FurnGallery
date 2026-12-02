package com.FurnGallery.service.impl;

import org.springframework.stereotype.Service;

import com.FurnGallery.service.ShippingService;

@Service
public class ShippingServiceImpl implements ShippingService {

    @Override
    public Double calculateShippingCharge(Double subtotal, String shippingType) {
        // We're using per-product shipping charges from the Product entity
        // This method is kept for compatibility but not used
        return 0.0;
    }
}