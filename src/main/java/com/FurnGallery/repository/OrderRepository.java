package com.FurnGallery.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.FurnGallery.model.Order;
import com.FurnGallery.model.UserDtls;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    
    // Add this method - it was missing!
    List<Order> findByUser(UserDtls user);
    
    List<Order> findByUserOrderByOrderDateDesc(UserDtls user);
    
    Page<Order> findByUserOrderByOrderDateDesc(UserDtls user, Pageable pageable);
    
    Order findByOrderId(String orderId);
    
    @Query("SELECT o FROM Order o ORDER BY o.orderDate DESC")
    List<Order> findAllOrders();
    
    @Query("SELECT o FROM Order o WHERE o.orderStatus = :status ORDER BY o.orderDate DESC")
    List<Order> findByStatus(@Param("status") String status);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderStatus = :status")
    Long countByStatus(@Param("status") String status);
    
    @Query("SELECT o FROM Order o WHERE LOWER(o.orderId) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(o.user.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Order> searchOrders(@Param("query") String query);
    
    
    @Query("SELECT DATE(o.orderDate), SUM(o.totalAmount) FROM Order o WHERE o.orderDate BETWEEN :start AND :end AND o.orderStatus = 'DELIVERED' GROUP BY DATE(o.orderDate) ORDER BY DATE(o.orderDate)")
    List<Object[]> getDailySales(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT YEAR(o.orderDate), MONTH(o.orderDate), SUM(o.totalAmount) FROM Order o WHERE o.orderStatus = 'DELIVERED' GROUP BY YEAR(o.orderDate), MONTH(o.orderDate) ORDER BY YEAR(o.orderDate) DESC, MONTH(o.orderDate) DESC")
    List<Object[]> getMonthlySales();

    @Query("SELECT p.title, SUM(oi.quantity) FROM OrderItem oi JOIN oi.product p JOIN oi.order o WHERE o.orderStatus = 'DELIVERED' GROUP BY p.id ORDER BY SUM(oi.quantity) DESC")
    List<Object[]> findTopSellingProducts(Pageable pageable);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.orderStatus = 'DELIVERED'")
    Double getTotalRevenue();

    @Query("SELECT COALESCE(AVG(o.totalAmount), 0) FROM Order o WHERE o.orderStatus = 'DELIVERED'")
    Double getAverageOrderValue();
    
 // Add this method to get product prices for top selling products
    @Query("SELECT p.title, SUM(oi.quantity), p.price FROM OrderItem oi JOIN oi.product p JOIN oi.order o WHERE o.orderStatus = 'DELIVERED' GROUP BY p.id ORDER BY SUM(oi.quantity) DESC")
    List<Object[]> findTopSellingProductsWithPrice(Pageable pageable);
}