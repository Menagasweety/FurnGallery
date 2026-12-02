package com.FurnGallery.service;

import com.FurnGallery.model.Order;

public interface InvoiceService {
    byte[] generateInvoice(Order order);
    String getInvoiceFilename(Order order);
}