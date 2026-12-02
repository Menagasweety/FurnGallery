package com.FurnGallery.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.FurnGallery.model.Order;
import com.FurnGallery.model.OrderItem;
import com.FurnGallery.model.Product;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.service.EmailService;
import com.FurnGallery.service.OrderService;
import com.FurnGallery.service.ProductService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;
    
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private EmailService emailService;

    @GetMapping("/confirmation/{id}")
    public String orderConfirmation(@PathVariable Integer id, HttpSession session, Model model) {
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        Order order = orderService.getOrderById(id);
        if (order == null || !order.getUser().getId().equals(user.getId())) {
            return "redirect:/";
        }

        model.addAttribute("order", order);
        return "order/confirmation";
    }

    @GetMapping("/history")
    public String orderHistory(HttpSession session, Model model,
                               @RequestParam(defaultValue = "0") Integer pageNo,
                               @RequestParam(defaultValue = "5") Integer pageSize) {
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        Page<Order> page = orderService.getUserOrdersPagination(user, pageNo, pageSize);
        
        model.addAttribute("orders", page.getContent());
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalItems", page.getTotalElements());

        return "order/history";
    }

    @GetMapping("/details/{id}")
    public String orderDetails(@PathVariable Integer id, HttpSession session, Model model) {
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        Order order = orderService.getOrderById(id);
        if (order == null || !order.getUser().getId().equals(user.getId())) {
            return "redirect:/order/history";
        }

        model.addAttribute("order", order);
        return "order/details";
    }
    
    @PostMapping("/cancel/{id}")
    public String cancelOrder(@PathVariable Integer id, 
                             HttpSession session, 
                             RedirectAttributes redirectAttributes) {
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        Order order = orderService.getOrderById(id);
        if (order == null || !order.getUser().getId().equals(user.getId())) {
            return "redirect:/order/history";
        }

        // Check if order can be cancelled (only PENDING or CONFIRMED)
        if (order.getOrderStatus().equals("PENDING") || order.getOrderStatus().equals("CONFIRMED")) {
            try {
                // Set cancelled by USER
                order.setCancelledBy("USER");
                order.setOrderStatus("CANCELLED");
                
                // Restore stock
                for (OrderItem item : order.getItems()) {
                    Product product = item.getProduct();
                    product.setStock(product.getStock() + item.getQuantity());
                    productService.updateProduct(product, null, null);
                }
                
                // Set payment status based on what was paid
                if ("PAID".equals(order.getPaymentStatus())) {
                    order.setPaymentStatus("REFUNDED");
                } else if ("ADVANCE_PAID".equals(order.getPaymentStatus())) {
                    order.setPaymentStatus("ADVANCE_REFUNDED");
                } else {
                    order.setPaymentStatus("CANCELLED");
                }
                
                orderService.updateOrder(order);
                
                // Send cancellation email
                emailService.sendOrderCancelledEmail(user, order, "USER");
                
                redirectAttributes.addFlashAttribute("succMsg", "Order cancelled successfully!");
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("errorMsg", "Error cancelling order: " + e.getMessage());
            }
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Order cannot be cancelled at this stage.");
        }

        return "redirect:/order/details/" + id;
    }
}