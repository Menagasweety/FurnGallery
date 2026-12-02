package com.FurnGallery.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;

import com.FurnGallery.model.Order;
import com.FurnGallery.model.UserDtls;

public interface OrderService {
    
    Order createOrder(UserDtls user, String shippingAddress, String paymentMethod);
    
    Order getOrderById(Integer id);
    
    Order getOrderByOrderId(String orderId);
    
    List<Order> getUserOrders(UserDtls user);
    
    Page<Order> getUserOrdersPagination(UserDtls user, Integer pageNo, Integer pageSize);
    
    List<Order> getAllOrders();
    
    Order updateOrderStatus(Integer orderId, String status);
    
    Order updateOrder(Order order); // NEW: Direct order update
    
    String generateOrderId();
    
    Long getTotalOrders();
    
    Long getPendingOrders();
    
    Long getDeliveredOrders();
    
    Long getCancelledOrders();
    
    List<Order> searchOrders(String query);
    
    List<Order> getOrdersByStatus(String status);
    
    Map<String, Long> getOrderStatusCounts();
    
    Map<String, Double> getDailySales(int days);
    
    Map<String, Double> getMonthlySales(int months);
    
    List<Object[]> getTopSellingProducts(int limit);
    
    Double getTotalRevenue();
    
    Double getAverageOrderValue();
}