package com.FurnGallery.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.FurnGallery.model.Order;
import com.FurnGallery.model.OrderItem;
import com.FurnGallery.model.Product;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.repository.CartRepository;
import com.FurnGallery.repository.OrderItemRepository;
import com.FurnGallery.repository.OrderRepository;
import com.FurnGallery.service.EmailService;
import com.FurnGallery.service.OrderService;
import com.FurnGallery.service.ProductService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private CartRepository cartRepository;

    @GetMapping("/")
    public String checkoutPage(HttpSession session, Model model) {
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> cart = (Map<String, Object>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            return "redirect:/cart/";
        }

        List<Product> cartItems = new ArrayList<>();
        Map<String, Integer> cartQuantities = new HashMap<>();
        double subtotal = 0.0;
        double totalShipping = 0.0;

        for (Map.Entry<String, Object> entry : cart.entrySet()) {
            Object value = entry.getValue();

            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> item = (Map<String, Object>) value;

                Integer productId = ((Number) item.get("productId")).intValue();
                Integer quantity = ((Number) item.get("quantity")).intValue();

                Product product = productService.getProductById(productId);
                if (product != null && product.getIsActive() && product.getStock() >= quantity) {
                    cartItems.add(product);
                    cartQuantities.put(productId.toString(), quantity);
                    subtotal += product.getPrice() * quantity;
                    totalShipping += product.getShippingCharge() * quantity;
                }
            }
        }

        double total = subtotal + totalShipping;
        double gst = Math.round((total * 0.18) * 100.0) / 100.0;
        double grandTotal = total + gst;
        double advanceAmount = Math.round((grandTotal * 0.3) * 100.0) / 100.0;
        double balanceAmount = Math.round((grandTotal * 0.7) * 100.0) / 100.0;

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartQuantities", cartQuantities);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("totalShipping", totalShipping);
        model.addAttribute("total", total);
        model.addAttribute("gst", gst);
        model.addAttribute("grandTotal", grandTotal);
        model.addAttribute("advanceAmount", advanceAmount);
        model.addAttribute("balanceAmount", balanceAmount);
        model.addAttribute("user", user);
        model.addAttribute("tempOrderId", "TEMP" + System.currentTimeMillis());

        return "checkout";
    }

    @PostMapping("/place-order")
    public String placeOrder(@RequestParam String shippingName,
                             @RequestParam String shippingAddress,
                             @RequestParam String shippingCity,
                             @RequestParam String shippingState,
                             @RequestParam String shippingPincode,
                             @RequestParam String shippingMobile,
                             @RequestParam String paymentMethod,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {

        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "redirect:/signin";
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> cart = (Map<String, Object>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            return "redirect:/cart/";
        }

        for (Map.Entry<String, Object> entry : cart.entrySet()) {
            Object value = entry.getValue();

            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> item = (Map<String, Object>) value;

                Integer productId = ((Number) item.get("productId")).intValue();
                Integer quantity = ((Number) item.get("quantity")).intValue();

                Product product = productService.getProductById(productId);

                if (product == null) {
                    redirectAttributes.addFlashAttribute("errorMsg",
                            "A product in your cart is no longer available.");
                    return "redirect:/cart/";
                }

                if (!product.getIsActive()) {
                    redirectAttributes.addFlashAttribute("errorMsg",
                            "'" + product.getTitle() + "' is no longer active.");
                    return "redirect:/cart/";
                }

                if (product.getStock() < quantity) {
                    redirectAttributes.addFlashAttribute("errorMsg",
                            "Sorry! '" + product.getTitle() + "' only has " + product.getStock() +
                                    " units left. You have " + quantity + " in your cart.");
                    return "redirect:/cart/";
                }
            }
        }

        try {
            Order order = orderService.createOrder(user, shippingAddress, paymentMethod);

            order.setShippingName(shippingName);
            order.setShippingAddress(shippingAddress);
            order.setBillingAddress(shippingAddress);
            order.setShippingCity(shippingCity);
            order.setShippingState(shippingState);
            order.setShippingPincode(shippingPincode);
            order.setShippingMobile(shippingMobile);

            List<OrderItem> orderItems = new ArrayList<>();
            double subtotal = 0.0;
            double totalShipping = 0.0;

            for (Map.Entry<String, Object> entry : cart.entrySet()) {
                Object value = entry.getValue();

                if (value instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> item = (Map<String, Object>) value;

                    Integer productId = ((Number) item.get("productId")).intValue();
                    Integer quantity = ((Number) item.get("quantity")).intValue();

                    Product product = productService.getProductById(productId);

                    if (product != null && product.getIsActive()) {
                        if (product.getStock() < quantity) {
                            redirectAttributes.addFlashAttribute("errorMsg",
                                    "Insufficient stock for " + product.getTitle());
                            return "redirect:/cart/";
                        }

                        OrderItem orderItem = new OrderItem();
                        orderItem.setOrder(order);
                        orderItem.setProduct(product);
                        orderItem.setQuantity(quantity);
                        orderItem.setPrice(product.getPrice());
                        orderItem.setShippingCharge(product.getShippingCharge());
                        orderItem.setTotalPrice((product.getPrice() * quantity) + (product.getShippingCharge() * quantity));
                        orderItem.setSize((String) item.get("size"));

                        orderItemRepository.save(orderItem);
                        orderItems.add(orderItem);

                        subtotal += product.getPrice() * quantity;
                        totalShipping += product.getShippingCharge() * quantity;

                        product.setStock(product.getStock() - quantity);
                        productService.updateProduct(product, null, null);
                    }
                }
            }

            double total = subtotal + totalShipping;
            double gst = Math.round((total * 0.18) * 100.0) / 100.0;
            double grandTotal = total + gst;
            double advanceAmount = Math.round((grandTotal * 0.3) * 100.0) / 100.0;
            double balanceAmount = Math.round((grandTotal * 0.7) * 100.0) / 100.0;

            order.setItems(orderItems);
            order.setSubtotal(subtotal);
            order.setShippingCharge(totalShipping);
            order.setGst(gst);
            order.setTotalAmount(grandTotal);

            if ("PART".equals(paymentMethod)) {
                order.setPaymentStatus("ADVANCE_PAID");
                order.setAdvanceAmount(advanceAmount);
                order.setBalanceAmount(balanceAmount);
            } else if ("UPI".equals(paymentMethod)) {
                order.setPaymentStatus("PAID");
            } else {
                order.setPaymentStatus("PENDING");
            }

            orderRepository.save(order);

            try {
                emailService.sendOrderConfirmationEmail(user, order);
                System.out.println("✅ Order confirmation email sent to: " + user.getEmail());
            } catch (Exception e) {
                System.out.println("❌ Error sending email: " + e.getMessage());
            }

            session.removeAttribute("cart");
            cartRepository.deleteByUser(user);
            session.setAttribute("cartCount", 0);

            redirectAttributes.addFlashAttribute("succMsg",
                    "Order placed successfully! Your order ID is: " + order.getOrderId());

            return "redirect:/order/confirmation/" + order.getId();

        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMsg", "Error placing order: " + e.getMessage());
            return "redirect:/checkout/";
        }
    }

    @GetMapping("/test-email-direct")
    @ResponseBody
    public String testEmailDirect(HttpSession session) {
        UserDtls user = (UserDtls) session.getAttribute("user");
        if (user == null) {
            return "❌ Please login first";
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("menagasweety.2810@gmail.com");
            message.setTo(user.getEmail());
            message.setSubject("Test Email from FurnGallery");
            message.setText("This is a test email to verify SMTP is working.");

            mailSender.send(message);

            return "✅ Test email sent successfully to " + user.getEmail();
        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Error: " + e.getMessage();
        }
    }
}