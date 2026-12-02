package com.FurnGallery.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.FurnGallery.model.Order;
import com.FurnGallery.model.OrderItem;
import com.FurnGallery.model.Product;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.repository.OrderItemRepository;
import com.FurnGallery.repository.OrderRepository;
import com.FurnGallery.repository.ProductRepository;
import com.FurnGallery.service.EmailService;
import com.FurnGallery.service.OrderService;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private EmailService emailService;

    @Override
    @Transactional
    public Order createOrder(UserDtls user, String shippingAddress, String paymentMethod) {
        Order order = new Order();
        order.setOrderId(generateOrderId());
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setShippingAddress(shippingAddress);
        order.setBillingAddress(shippingAddress);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus("PENDING");
        order.setOrderStatus("PENDING");
        order.setSubtotal(0.0);
        order.setShippingCharge(0.0);
        order.setGst(0.0);
        order.setTotalAmount(0.0);
        
        Order savedOrder = orderRepository.save(order);
        
        // Send order confirmation email AFTER saving the order
        
        return savedOrder;
    }

    @Override
    public Order getOrderById(Integer id) {
        return orderRepository.findById(id).orElse(null);
    }

    @Override
    public Order getOrderByOrderId(String orderId) {
        return orderRepository.findByOrderId(orderId);
    }

    @Override
    public List<Order> getUserOrders(UserDtls user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    @Override
    public Page<Order> getUserOrdersPagination(UserDtls user, Integer pageNo, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "orderDate"));
        return orderRepository.findByUserOrderByOrderDateDesc(user, pageable);
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAllOrders();
    }

    @Override
    @Transactional
    public Order updateOrderStatus(Integer orderId, String status) {
        Order order = getOrderById(orderId);
        if (order != null) {
            String oldStatus = order.getOrderStatus();
            String oldPaymentStatus = order.getPaymentStatus();
            String cancelledBy = order.getCancelledBy();
            
            System.out.println("=== ORDER STATUS UPDATE ===");
            System.out.println("Order ID: " + order.getOrderId());
            System.out.println("Old Status: " + oldStatus + ", New Status: " + status);
            System.out.println("Old Payment: " + oldPaymentStatus);
            System.out.println("Cancelled By: " + cancelledBy);
            
            // Set the new status
            order.setOrderStatus(status);
            
            // ===== PAYMENT STATUS LOGIC BASED ON ORDER STATUS =====
            
            // CASE 1: DELIVERED
            if (status.equals("DELIVERED")) {
                order.setPaymentStatus("PAID");
                System.out.println("Order DELIVERED → Payment set to PAID");
            }
            
            // CASE 2: CANCELLED
            else if (status.equals("CANCELLED")) {
                // Restore stock for cancelled orders
                for (OrderItem item : order.getItems()) {
                    Product product = item.getProduct();
                    product.setStock(product.getStock() + item.getQuantity());
                    productRepository.save(product);
                    System.out.println("Restored " + item.getQuantity() + " units of " + product.getTitle());
                }
                
                // Determine who cancelled (if not set, it's admin)
                String canceller = order.getCancelledBy() != null ? order.getCancelledBy() : "ADMIN";
                
                // Set payment status based on previous state
                if (oldPaymentStatus.equals("PAID")) {
                    order.setPaymentStatus("REFUNDED");
                    System.out.println("Order CANCELLED by " + canceller + " (was PAID) → Payment set to REFUNDED");
                } else if (oldPaymentStatus.equals("ADVANCE_PAID")) {
                    order.setPaymentStatus("ADVANCE_REFUNDED");
                    System.out.println("Order CANCELLED by " + canceller + " (advance paid) → Payment set to ADVANCE_REFUNDED");
                } else {
                    order.setPaymentStatus("CANCELLED");
                    System.out.println("Order CANCELLED by " + canceller + " (was not PAID) → Payment set to CANCELLED");
                }
            }
            
            // CASE 3: CONFIRMED or SHIPPED
            else if (status.equals("CONFIRMED") || status.equals("SHIPPED")) {
                // If coming from CANCELLED, reset payment to PENDING
                if (oldStatus.equals("CANCELLED")) {
                    order.setPaymentStatus("PENDING");
                    System.out.println("Order changed from CANCELLED to " + status + " → Payment set to PENDING");
                }
                // If coming from DELIVERED, reset to PENDING
                else if (oldStatus.equals("DELIVERED")) {
                    order.setPaymentStatus("PENDING");
                    System.out.println("Order changed from DELIVERED to " + status + " → Payment set to PENDING");
                }
                // Otherwise keep as is (PENDING/ADVANCE_PAID)
            }
            
            // CASE 4: PENDING (default)
            else {
                // If coming from DELIVERED or PAID, reset
                if (oldStatus.equals("DELIVERED") || oldPaymentStatus.equals("PAID")) {
                    order.setPaymentStatus("PENDING");
                    System.out.println("Order reset from DELIVERED/PAID to PENDING → Payment set to PENDING");
                }
            }
            
            // If this is an admin cancellation via this method, ensure cancelledBy is set
            if ("CANCELLED".equals(status) && order.getCancelledBy() == null) {
                order.setCancelledBy("ADMIN");
            }
            
            Order updatedOrder = orderRepository.save(order);
            System.out.println("Final Status: " + updatedOrder.getOrderStatus() + 
                              ", Final Payment: " + updatedOrder.getPaymentStatus() +
                              ", Cancelled By: " + updatedOrder.getCancelledBy());
            System.out.println("==========================");
            
            // Send status update email AFTER status change
            try {
                if (!oldStatus.equals(status)) {
                    emailService.sendOrderStatusUpdateEmail(order.getUser(), updatedOrder);
                    System.out.println("Status update email sent/queued for order: " + updatedOrder.getOrderId());
                }
                
                // Send payment confirmation emails based on status
                if (status.equals("DELIVERED") && "PAID".equals(updatedOrder.getPaymentStatus())) {
                    if ("PART".equals(order.getPaymentMethod())) {
                        emailService.sendAdvancePaymentConfirmationEmail(order.getUser(), updatedOrder);
                    } else {
                        emailService.sendPaymentConfirmationEmail(order.getUser(), updatedOrder);
                    }
                    System.out.println("Payment confirmation email sent for order: " + updatedOrder.getOrderId());
                }
                
            } catch (Exception e) {
                System.out.println("Error sending email: " + e.getMessage());
            }
            
            return updatedOrder;
        }
        return null;
    }
    
    @Override
    @Transactional
    public Order updateOrder(Order order) {
        return orderRepository.save(order);
    }

    @Override
    public String generateOrderId() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = dtf.format(LocalDateTime.now());
        String randomPart = String.format("%04d", new Random().nextInt(10000));
        return "ORD" + datePart + randomPart;
    }

    @Override
    public Long getTotalOrders() {
        return orderRepository.count();
    }

    @Override
    public Long getPendingOrders() {
        return orderRepository.countByStatus("PENDING");
    }

    @Override
    public Long getDeliveredOrders() {
        return orderRepository.countByStatus("DELIVERED");
    }

    @Override
    public Long getCancelledOrders() {
        return orderRepository.countByStatus("CANCELLED");
    }

    public OrderItemRepository getOrderItemRepository() {
        return orderItemRepository;
    }

    public void setOrderItemRepository(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }
    
    @Override
    public List<Order> searchOrders(String query) {
        return orderRepository.searchOrders(query);
    }

    @Override
    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status);
    }
    
    @Override
    public Map<String, Long> getOrderStatusCounts() {
        Map<String, Long> counts = new HashMap<>();
        counts.put("PENDING", orderRepository.countByStatus("PENDING"));
        counts.put("CONFIRMED", orderRepository.countByStatus("CONFIRMED"));
        counts.put("SHIPPED", orderRepository.countByStatus("SHIPPED"));
        counts.put("DELIVERED", orderRepository.countByStatus("DELIVERED"));
        counts.put("CANCELLED", orderRepository.countByStatus("CANCELLED"));
        return counts;
    }

    @Override
    public Map<String, Double> getDailySales(int days) {
        Map<String, Double> dailySales = new LinkedHashMap<>();
        
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(days - 1).with(LocalTime.MIN);
        
        List<Object[]> results = orderRepository.getDailySales(startDate, endDate);
        
        // Create a map of date to sales for easy lookup
        Map<LocalDate, Double> salesMap = new HashMap<>();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        for (Object[] result : results) {
            if (result[0] != null && result[1] != null) {
                LocalDate date = LocalDate.parse(result[0].toString(), dateFormatter);
                Double sales = ((Number) result[1]).doubleValue();
                salesMap.put(date, sales);
            }
        }
        
        // Fill in all days in the range
        DateTimeFormatter displayFormatter = DateTimeFormatter.ofPattern("EEE");
        LocalDate currentDate = startDate.toLocalDate();
        
        for (int i = 0; i < days; i++) {
            String dayName = currentDate.format(displayFormatter);
            Double sales = salesMap.getOrDefault(currentDate, 0.0);
            dailySales.put(dayName, sales);
            currentDate = currentDate.plusDays(1);
        }
        
        return dailySales;
    }

    @Override
    public Map<String, Double> getMonthlySales(int months) {
        Map<String, Double> monthlySales = new LinkedHashMap<>();
        
        List<Object[]> results = orderRepository.getMonthlySales();
        
        // Take only the requested number of months
        int count = 0;
        for (Object[] result : results) {
            if (count >= months) break;
            
            if (result[0] != null && result[1] != null && result[2] != null) {
                Integer year = ((Number) result[0]).intValue();
                Integer month = ((Number) result[1]).intValue();
                Double sales = ((Number) result[2]).doubleValue();
                
                String monthYear = String.format("%d-%02d", year, month);
                monthlySales.put(monthYear, sales);
                count++;
            }
        }
        
        return monthlySales;
    }

    @Override
    public List<Object[]> getTopSellingProducts(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        try {
            // Use the query that includes price
            List<Object[]> results = orderRepository.findTopSellingProductsWithPrice(pageable);
            System.out.println("Top Products with price: " + (results != null ? results.size() : 0));
            if (results != null) {
                for (Object[] product : results) {
                    System.out.println("Product: " + product[0] + 
                                     ", Units: " + product[1] + 
                                     ", Price: " + (product.length > 2 ? product[2] : "N/A"));
                }
            }
            return results != null ? results : new ArrayList<>();
        } catch (Exception e) {
            System.out.println("Error getting top products: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    public Double getTotalRevenue() {
        try {
            Double revenue = orderRepository.getTotalRevenue();
            return revenue != null ? revenue : 0.0;
        } catch (Exception e) {
            System.out.println("Error getting total revenue: " + e.getMessage());
            return 0.0;
        }
    }

    @Override
    public Double getAverageOrderValue() {
        try {
            Double avg = orderRepository.getAverageOrderValue();
            return avg != null ? avg : 0.0;
        } catch (Exception e) {
            System.out.println("Error getting average order value: " + e.getMessage());
            return 0.0;
        }
    }
    
}