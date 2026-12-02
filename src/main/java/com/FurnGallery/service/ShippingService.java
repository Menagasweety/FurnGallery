package com.FurnGallery.service;

public interface ShippingService {
    // We're using per-product shipping, so this is simplified
    Double calculateShippingCharge(Double subtotal, String shippingType);
}