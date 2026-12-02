package com.FurnGallery.controller;

import com.FurnGallery.model.Order;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.service.InvoiceService;
import com.FurnGallery.service.OrderService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.OutputStream;

@Controller
@RequestMapping("/invoice")
public class InvoiceController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private InvoiceService invoiceService;

    @GetMapping("/download/{orderId}")
    public void downloadInvoice(@PathVariable Integer orderId, 
                                HttpServletResponse response,
                                HttpSession session) {
        
        UserDtls user = (UserDtls) session.getAttribute("user");
        
        try {
            Order order = orderService.getOrderById(orderId);
            
            // Security check
            if (order == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found");
                return;
            }
            
            // Check if user is authorized (owns the order or is admin)
            if (user == null || (!user.getId().equals(order.getUser().getId()) && 
                !"ROLE_ADMIN".equals(user.getRole()))) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
                return;
            }

            // Allow invoice for SHIPPED or DELIVERED orders
            if (!"SHIPPED".equals(order.getOrderStatus()) && 
                !"DELIVERED".equals(order.getOrderStatus())) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, 
                    "Invoice only available for SHIPPED or DELIVERED orders");
                return;
            }

            // Generate PDF
            byte[] pdfData = invoiceService.generateInvoice(order);
            String filename = invoiceService.getInvoiceFilename(order);

            // Set response headers for PDF download
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
            response.setContentLength(pdfData.length);

            // Write PDF to response
            OutputStream os = response.getOutputStream();
            os.write(pdfData);
            os.flush();
            os.close();

        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                    "Error generating invoice: " + e.getMessage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}