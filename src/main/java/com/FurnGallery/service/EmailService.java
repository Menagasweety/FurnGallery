package com.FurnGallery.service;

import com.FurnGallery.model.Order;
import com.FurnGallery.model.UserDtls;

public interface EmailService {
    void sendOrderConfirmationEmail(UserDtls user, Order order);
    void sendOrderStatusUpdateEmail(UserDtls user, Order order);
    void sendPaymentConfirmationEmail(UserDtls user, Order order);
    void sendAdvancePaymentConfirmationEmail(UserDtls user, Order order);
    void sendOrderCancelledEmail(UserDtls user, Order order, String cancelledBy);
    
}