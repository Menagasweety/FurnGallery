package com.FurnGallery.service.impl;

import com.FurnGallery.model.Order;
import com.FurnGallery.model.OrderItem;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;

@Service  // No @Primary needed since you deleted the other file
public class RealEmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    private static final String FROM_EMAIL = "menagasweety.2810@gmail.com";  // ✅ Updated
    private static final String EMAIL_LOG_DIR = "emails/";

    @Override
    public void sendOrderConfirmationEmail(UserDtls user, Order order) {
        try {
            String subject = "Order Confirmation - FurnGallery - " + order.getOrderId();
            String content = buildOrderConfirmationContent(user, order);
            
            // Send real email
            sendEmail(user.getEmail(), subject, content);
            
            // Also save to file as backup
            saveToFile(user, order, "order_" + order.getOrderId() + ".txt", content);
            
            System.out.println("✅ REAL EMAIL SENT to: " + user.getEmail());
            
        } catch (Exception e) {
            System.out.println("❌ Error sending real email: " + e.getMessage());
            e.printStackTrace();
            
            // Fallback to file only
            try {
                String content = buildOrderConfirmationContent(user, order);
                saveToFile(user, order, "order_" + order.getOrderId() + ".txt", content);
                System.out.println("✅ Email saved to file as fallback");
            } catch (Exception ex) {
                System.out.println("❌ Fallback also failed: " + ex.getMessage());
            }
        }
    }

    @Override
    public void sendPaymentConfirmationEmail(UserDtls user, Order order) {
        try {
            String subject = "Payment Confirmed - FurnGallery - " + order.getOrderId();
            String content = buildPaymentConfirmationContent(user, order);
            
            sendEmail(user.getEmail(), subject, content);
            saveToFile(user, order, "payment_" + order.getOrderId() + ".txt", content);
            
            System.out.println("✅ REAL PAYMENT EMAIL SENT to: " + user.getEmail());
            
        } catch (Exception e) {
            System.out.println("❌ Error sending email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void sendAdvancePaymentConfirmationEmail(UserDtls user, Order order) {
        try {
            String subject = "Advance Payment Received - FurnGallery - " + order.getOrderId();
            String content = buildAdvancePaymentContent(user, order);
            
            sendEmail(user.getEmail(), subject, content);
            saveToFile(user, order, "advance_" + order.getOrderId() + ".txt", content);
            
            System.out.println("✅ REAL ADVANCE EMAIL SENT to: " + user.getEmail());
            
        } catch (Exception e) {
            System.out.println("❌ Error sending email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void sendOrderStatusUpdateEmail(UserDtls user, Order order) {
        try {
            String subject = "Order Status Update - " + order.getOrderId();
            String content = buildStatusUpdateContent(user, order);
            
            sendEmail(user.getEmail(), subject, content);
            saveToFile(user, order, "status_" + order.getOrderId() + ".txt", content);
            
            System.out.println("✅ REAL STATUS EMAIL SENT to: " + user.getEmail());
            
        } catch (Exception e) {
            System.out.println("❌ Error sending email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void sendOrderCancelledEmail(UserDtls user, Order order, String cancelledBy) {
        try {
            String subject = "Order Cancelled - FurnGallery - " + order.getOrderId();
            String content = buildCancelledContent(user, order, cancelledBy);
            
            sendEmail(user.getEmail(), subject, content);
            saveToFile(user, order, "cancel_" + order.getOrderId() + ".txt", content);
            
            System.out.println("✅ REAL CANCELLATION EMAIL SENT to: " + user.getEmail());
            
        } catch (Exception e) {
            System.out.println("❌ Error sending email: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void sendEmail(String to, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(FROM_EMAIL);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);
        
        mailSender.send(message);
    }

    private void saveToFile(UserDtls user, Order order, String filename, String content) {
        try {
            File dir = new File(EMAIL_LOG_DIR);
            if (!dir.exists()) dir.mkdirs();
            
            try (PrintWriter out = new PrintWriter(new FileWriter(EMAIL_LOG_DIR + filename))) {
                out.println("TO: " + user.getEmail());
                out.println("=".repeat(60));
                out.println(content);
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error saving email to file: " + e.getMessage());
        }
    }

    private String buildOrderConfirmationContent(UserDtls user, Order order) {
        StringBuilder email = new StringBuilder();
        email.append("FurnGallery Order Confirmation\n");
        email.append("=".repeat(60)).append("\n\n");
        email.append("Dear ").append(user.getName()).append(",\n\n");
        email.append("Thank you for your order!\n\n");
        email.append("Order ID: ").append(order.getOrderId()).append("\n");
        email.append("Order Date: ").append(order.getOrderDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"))).append("\n");
        email.append("Payment Method: ").append(getPaymentMethodDisplay(order.getPaymentMethod())).append("\n\n");
        
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            email.append("Order Items:\n");
            for (OrderItem item : order.getItems()) {
                email.append("- ").append(item.getProduct().getTitle())
                     .append(" x ").append(item.getQuantity())
                     .append(" = ₹").append(String.format("%,.2f", item.getTotalPrice())).append("\n");
            }
            email.append("\n");
        }
        
        email.append("Subtotal: ₹").append(String.format("%,.2f", order.getSubtotal() != null ? order.getSubtotal() : 0)).append("\n");
        email.append("Shipping: ₹").append(String.format("%,.2f", order.getShippingCharge() != null ? order.getShippingCharge() : 0)).append("\n");
        email.append("GST (18%): ₹").append(String.format("%,.2f", order.getGst() != null ? order.getGst() : 0)).append("\n");
        email.append("Total Amount: ₹").append(String.format("%,.2f", order.getTotalAmount() != null ? order.getTotalAmount() : 0)).append("\n\n");
        
        email.append("We will notify you when your order status changes.\n\n");
        email.append("Thanks for shopping with FurnGallery!\n");
        email.append("Visit us at: www.furngallery.com");
        
        return email.toString();
    }

    private String buildPaymentConfirmationContent(UserDtls user, Order order) {
        return "Dear " + user.getName() + ",\n\n" +
               "Your payment of ₹" + String.format("%,.2f", order.getTotalAmount()) + 
               " has been confirmed.\n\n" +
               "Order ID: " + order.getOrderId() + "\n\n" +
               "Thanks for shopping with FurnGallery!";
    }

    private String buildAdvancePaymentContent(UserDtls user, Order order) {
        return "Dear " + user.getName() + ",\n\n" +
               "Your advance payment of ₹" + String.format("%,.2f", order.getAdvanceAmount()) + 
               " has been received.\n\n" +
               "Order ID: " + order.getOrderId() + "\n" +
               "Total Amount: ₹" + String.format("%,.2f", order.getTotalAmount()) + "\n" +
               "Balance Amount: ₹" + String.format("%,.2f", order.getBalanceAmount()) + "\n\n" +
               "Please pay the balance at time of delivery.\n\n" +
               "Thanks for shopping with FurnGallery!";
    }

    private String buildStatusUpdateContent(UserDtls user, Order order) {
        return "Dear " + user.getName() + ",\n\n" +
               "Your order " + order.getOrderId() + " status has been updated to:\n" +
               "STATUS: " + order.getOrderStatus() + "\n\n" +
               "Thanks for shopping with FurnGallery!";
    }

    private String buildCancelledContent(UserDtls user, Order order, String cancelledBy) {
        StringBuilder email = new StringBuilder();
        email.append("Dear ").append(user.getName()).append(",\n\n");
        
        if ("USER".equals(cancelledBy)) {
            email.append("Your order has been cancelled successfully as per your request.\n\n");
        } else {
            email.append("Your order has been cancelled by the administrator.\n\n");
        }
        
        email.append("Order ID: ").append(order.getOrderId()).append("\n");
        
        if (order.getAdvanceAmount() != null && order.getAdvanceAmount() > 0) {
            email.append("Advance Paid: ₹").append(String.format("%,.2f", order.getAdvanceAmount())).append("\n");
            email.append("Refund Status: ").append(order.getPaymentStatus()).append("\n");
            email.append("Refund will be processed within 5-7 working days.\n\n");
        }
        
        email.append("Thanks for shopping with FurnGallery!");
        
        return email.toString();
    }

    private String getPaymentMethodDisplay(String method) {
        switch (method) {
            case "COD": return "Cash on Delivery";
            case "UPI": return "UPI Payment";
            case "PART": return "Part Payment (30% Advance)";
            default: return method;
        }
    }
}