package com.FurnGallery.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.FurnGallery.model.Cart;
import com.FurnGallery.model.Product;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.repository.CartRepository;
import com.FurnGallery.service.ProductService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CartRepository cartRepository;

    private void updateCartCountInSession(UserDtls user, HttpSession session) {
        int count = 0;

        if (user != null) {
            List<Cart> cartItems = cartRepository.findByUser(user);
            for (Cart item : cartItems) {
                count += item.getQuantity();
            }
        } else {
            @SuppressWarnings("unchecked")
            Map<String, Object> cart = (Map<String, Object>) session.getAttribute("cart");

            if (cart != null) {
                for (Object value : cart.values()) {
                    if (value instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> item = (Map<String, Object>) value;
                        Object qtyObj = item.get("quantity");
                        if (qtyObj instanceof Number) {
                            count += ((Number) qtyObj).intValue();
                        }
                    }
                }
            }
        }

        session.setAttribute("cartCount", count);
    }

    @GetMapping("/")
    public String viewCart(HttpSession session, Model model) {
        UserDtls user = (UserDtls) session.getAttribute("user");

        if (user != null) {
            loadCartFromDatabase(user, session);
        }

        Object cartObj = session.getAttribute("cart");
        Map<String, Object> cart = new HashMap<>();

        if (cartObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> tempCart = (Map<String, Object>) cartObj;

            for (Map.Entry<String, Object> entry : tempCart.entrySet()) {
                if (entry.getValue() instanceof Map) {
                    cart.put(entry.getKey(), entry.getValue());
                }
            }
        }

        List<Product> cartItems = new ArrayList<>();
        Map<String, Integer> cartQuantities = new HashMap<>();
        Map<String, String> cartSizes = new HashMap<>();
        double subtotal = 0.0;
        double totalShipping = 0.0;

        for (Map.Entry<String, Object> entry : cart.entrySet()) {
            String cartKey = entry.getKey();
            Object value = entry.getValue();

            if (!(value instanceof Map)) {
                continue;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> item = (Map<String, Object>) value;

            Integer productId;
            Integer quantity;
            String size = null;

            try {
                productId = ((Number) item.get("productId")).intValue();
                quantity = ((Number) item.get("quantity")).intValue();

                Object sizeObj = item.get("size");
                if (sizeObj != null) {
                    size = sizeObj.toString();
                }
            } catch (Exception e) {
                continue;
            }

            Product product = productService.getProductById(productId);
            if (product != null && product.getIsActive() && product.getStock() > 0) {
                cartItems.add(product);

                // Use cartKey instead of productId string to avoid collision for same product with different sizes
                cartQuantities.put(cartKey, quantity);

                if (size != null && !size.isEmpty()) {
                    cartSizes.put(cartKey, size);
                }

                subtotal += product.getPrice() * quantity;
                totalShipping += product.getShippingCharge() * quantity;
            }
        }

        session.setAttribute("cart", cart);
        updateCartCountInSession(user, session);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartQuantities", cartQuantities);
        model.addAttribute("cartSizes", cartSizes);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("totalShipping", totalShipping);
        model.addAttribute("total", subtotal + totalShipping);
        model.addAttribute("user", user);

        return "cart";
    }

    private void loadCartFromDatabase(UserDtls user, HttpSession session) {
        List<Cart> dbCartItems = cartRepository.findByUser(user);
        Map<String, Object> sessionCart = new HashMap<>();

        for (Cart cartItem : dbCartItems) {
            if (cartItem.getProduct() == null ||
                cartItem.getProduct().getStock() < cartItem.getQuantity() ||
                !cartItem.getProduct().getIsActive()) {
                cartRepository.delete(cartItem);
                continue;
            }

            String cartKey = cartItem.getProduct().getId().toString();
            if (cartItem.getSize() != null && !cartItem.getSize().isEmpty()) {
                cartKey += "-" + cartItem.getSize();
            }

            Map<String, Object> item = new HashMap<>();
            item.put("productId", cartItem.getProduct().getId());
            item.put("quantity", cartItem.getQuantity());

            if (cartItem.getSize() != null && !cartItem.getSize().isEmpty()) {
                item.put("size", cartItem.getSize());
            }

            sessionCart.put(cartKey, item);
        }

        // Important: overwrite session cart even if DB is empty
        session.setAttribute("cart", sessionCart);
        updateCartCountInSession(user, session);
    }

    @PostMapping("/add")
    @ResponseBody
    public Map<String, Object> addToCart(@RequestParam Integer productId,
                                         @RequestParam(defaultValue = "1") Integer quantity,
                                         @RequestParam(required = false) String size,
                                         HttpSession session) {

        Map<String, Object> response = new HashMap<>();
        UserDtls user = (UserDtls) session.getAttribute("user");

        try {
            Product product = productService.getProductById(productId);
            if (product == null || !product.getIsActive()) {
                response.put("success", false);
                response.put("message", "Product not available!");
                return response;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> cart = (Map<String, Object>) session.getAttribute("cart");
            if (cart == null) {
                cart = new HashMap<>();
            }

            Map<String, Object> cleanCart = new HashMap<>();
            for (Map.Entry<String, Object> entry : cart.entrySet()) {
                if (entry.getValue() instanceof Map) {
                    cleanCart.put(entry.getKey(), entry.getValue());
                }
            }
            cart = cleanCart;

            String cartKey = productId.toString();
            if (size != null && !size.isEmpty()) {
                cartKey += "-" + size;
            }

            int currentQuantity = 0;
            Object existingObj = cart.get(cartKey);

            if (existingObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> existingItem = (Map<String, Object>) existingObj;
                Object qtyObj = existingItem.get("quantity");
                if (qtyObj instanceof Number) {
                    currentQuantity = ((Number) qtyObj).intValue();
                }
            }

            int newQuantity = currentQuantity + quantity;

            if (newQuantity > product.getStock()) {
                response.put("success", false);
                response.put("message", "Only " + product.getStock() + " units available in stock! You already have " + currentQuantity + " in cart.");
                return response;
            }

            if (existingObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> existingItem = (Map<String, Object>) existingObj;
                existingItem.put("quantity", newQuantity);
                if (size != null && !size.isEmpty()) {
                    existingItem.put("size", size);
                }
            } else {
                Map<String, Object> newItem = new HashMap<>();
                newItem.put("productId", productId);
                newItem.put("quantity", quantity);
                if (size != null && !size.isEmpty()) {
                    newItem.put("size", size);
                }
                cart.put(cartKey, newItem);
            }

            if (user != null) {
                // NOTE:
                // This still assumes one cart row per product for that user.
                // If you support multiple sizes of the same product in DB,
                // repository methods must include size too.
                Optional<Cart> existingCart = cartRepository.findByUserAndProduct(user, product);

                if (existingCart.isPresent()) {
                    Cart cartItem = existingCart.get();
                    cartItem.setQuantity(newQuantity);
                    cartItem.setSize(size);
                    cartRepository.save(cartItem);
                } else {
                    Cart newCartItem = new Cart();
                    newCartItem.setUser(user);
                    newCartItem.setProduct(product);
                    newCartItem.setQuantity(quantity);
                    newCartItem.setSize(size);
                    cartRepository.save(newCartItem);
                }
            }

            session.setAttribute("cart", cart);
            updateCartCountInSession(user, session);

            response.put("success", true);
            response.put("message", "Product added to cart!");
            response.put("cartCount", session.getAttribute("cartCount"));

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
        }

        return response;
    }

    @PostMapping("/update")
    @ResponseBody
    public Map<String, Object> updateCart(@RequestParam String cartKey,
                                          @RequestParam Integer quantity,
                                          HttpSession session) {

        Map<String, Object> response = new HashMap<>();
        UserDtls user = (UserDtls) session.getAttribute("user");

        @SuppressWarnings("unchecked")
        Map<String, Object> cart = (Map<String, Object>) session.getAttribute("cart");

        if (cart == null || !cart.containsKey(cartKey)) {
            response.put("success", false);
            response.put("message", "Product not in cart!");
            return response;
        }

        Object itemObj = cart.get(cartKey);
        if (!(itemObj instanceof Map)) {
            cart.remove(cartKey);
            session.setAttribute("cart", cart);
            updateCartCountInSession(user, session);

            response.put("success", false);
            response.put("message", "Corrupted item removed!");
            response.put("cartCount", session.getAttribute("cartCount"));
            return response;
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> item = (Map<String, Object>) itemObj;

        String[] parts = cartKey.split("-");
        Integer productId = Integer.parseInt(parts[0]);
        Product product = productService.getProductById(productId);

        if (product == null || !product.getIsActive()) {
            cart.remove(cartKey);
            session.setAttribute("cart", cart);
            updateCartCountInSession(user, session);

            response.put("success", false);
            response.put("message", "Product is no longer available.");
            response.put("cartCount", session.getAttribute("cartCount"));
            return response;
        }

        if (quantity <= 0) {
            cart.remove(cartKey);

            if (user != null) {
                cartRepository.deleteByUserAndProduct(user, product);
            }
        } else {
            if (quantity > product.getStock()) {
                response.put("success", false);
                response.put("message", "Only " + product.getStock() + " units available!");
                return response;
            }

            item.put("quantity", quantity);

            if (user != null) {
                Optional<Cart> existingCart = cartRepository.findByUserAndProduct(user, product);
                if (existingCart.isPresent()) {
                    Cart cartItem = existingCart.get();
                    cartItem.setQuantity(quantity);
                    cartRepository.save(cartItem);
                }
            }
        }

        session.setAttribute("cart", cart);
        updateCartCountInSession(user, session);

        response.put("success", true);
        response.put("cartCount", session.getAttribute("cartCount"));

        return response;
    }

    @PostMapping("/remove")
    @ResponseBody
    public Map<String, Object> removeFromCart(@RequestParam String cartKey,
                                              HttpSession session) {

        Map<String, Object> response = new HashMap<>();
        UserDtls user = (UserDtls) session.getAttribute("user");

        @SuppressWarnings("unchecked")
        Map<String, Object> cart = (Map<String, Object>) session.getAttribute("cart");

        if (cart != null) {
            String[] parts = cartKey.split("-");
            Integer productId = Integer.parseInt(parts[0]);

            if (user != null) {
                Product product = productService.getProductById(productId);
                if (product != null) {
                    cartRepository.deleteByUserAndProduct(user, product);
                }
            }

            cart.remove(cartKey);
            session.setAttribute("cart", cart);
        }

        updateCartCountInSession(user, session);

        response.put("success", true);
        response.put("cartCount", session.getAttribute("cartCount"));

        return response;
    }

    @GetMapping("/count")
    @ResponseBody
    public Map<String, Integer> getCartCount(HttpSession session) {
        Map<String, Integer> response = new HashMap<>();
        UserDtls user = (UserDtls) session.getAttribute("user");

        int count = 0;

        if (user != null) {
            List<Cart> cartItems = cartRepository.findByUser(user);
            for (Cart item : cartItems) {
                count += item.getQuantity();
            }
        } else {
            @SuppressWarnings("unchecked")
            Map<String, Object> cart = (Map<String, Object>) session.getAttribute("cart");

            if (cart != null) {
                for (Object value : cart.values()) {
                    if (value instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> item = (Map<String, Object>) value;
                        Object qtyObj = item.get("quantity");
                        if (qtyObj instanceof Number) {
                            count += ((Number) qtyObj).intValue();
                        }
                    }
                }
            }
        }

        session.setAttribute("cartCount", count);
        response.put("count", count);
        return response;
    }

    @GetMapping("/check-availability")
    @ResponseBody
    public Map<String, Object> checkCartAvailability(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        UserDtls user = (UserDtls) session.getAttribute("user");

        @SuppressWarnings("unchecked")
        Map<String, Object> cart = (Map<String, Object>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            response.put("success", true);
            response.put("message", "Cart is empty");
            return response;
        }

        List<String> removedItems = new ArrayList<>();
        Map<String, Object> cleanedCart = new HashMap<>();

        for (Map.Entry<String, Object> entry : cart.entrySet()) {
            String cartKey = entry.getKey();
            Object value = entry.getValue();

            if (!(value instanceof Map)) {
                continue;
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> item = (Map<String, Object>) value;

            Integer productId = ((Number) item.get("productId")).intValue();
            Product product = productService.getProductById(productId);

            if (product == null || !product.getIsActive() || product.getStock() <= 0) {
                removedItems.add(product != null ? product.getTitle() : "Product");

                if (user != null && product != null) {
                    cartRepository.deleteByUserAndProduct(user, product);
                }
                continue;
            }

            cleanedCart.put(cartKey, value);
        }

        session.setAttribute("cart", cleanedCart);
        updateCartCountInSession(user, session);

        response.put("success", true);
        response.put("removedItems", removedItems);
        response.put("cartCount", session.getAttribute("cartCount"));

        return response;
    }

    @GetMapping("/clear-corrupted-cart")
    @ResponseBody
    public String clearCorruptedCart(HttpSession session) {
        session.removeAttribute("cart");
        session.removeAttribute("cartCount");
        return "Cart cleared! Please refresh and try adding items again.";
    }
}