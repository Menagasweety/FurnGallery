package com.FurnGallery.service;

import java.util.List;
import java.util.Map;

public interface ReportService {
    
    /**
     * Get total revenue from delivered orders
     */
    Double getTotalRevenue();
    
    /**
     * Get total number of orders
     */
    Long getTotalOrders();
    
    /**
     * Get average order value from delivered orders
     */
    Double getAverageOrderValue();
    
    /**
     * Get count of orders by status
     */
    Map<String, Long> getOrderStatusCounts();
    
    /**
     * Get daily sales for the last N days
     */
    Map<String, Double> getDailySales(int days);
    
    /**
     * Get monthly sales for the last N months
     */
    Map<String, Double> getMonthlySales(int months);
    
    /**
     * Get top selling products
     */
    List<Object[]> getTopSellingProducts(int limit);
}