package com.FurnGallery.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.FurnGallery.repository.OrderRepository;
import com.FurnGallery.service.ReportService;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderRepository orderRepository;

    @Override
    public Double getTotalRevenue() {
        Double revenue = orderRepository.getTotalRevenue();
        return revenue != null ? revenue : 0.0;
    }

    @Override
    public Long getTotalOrders() {
        return orderRepository.count();
    }

    @Override
    public Double getAverageOrderValue() {
        Double avg = orderRepository.getAverageOrderValue();
        return avg != null ? avg : 0.0;
    }

    @Override
    public Map<String, Long> getOrderStatusCounts() {
        Map<String, Long> statusCounts = new LinkedHashMap<>();
        
        String[] statuses = {"PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED"};
        
        for (String status : statuses) {
            Long count = orderRepository.countByStatus(status);
            statusCounts.put(status, count != null ? count : 0L);
        }
        
        return statusCounts;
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
        List<Object[]> results = orderRepository.findTopSellingProducts(pageable);
        
        return results != null ? results : List.of();
    }
}