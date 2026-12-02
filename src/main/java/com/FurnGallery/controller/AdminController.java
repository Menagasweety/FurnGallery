package com.FurnGallery.controller;

import java.io.IOException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.FurnGallery.model.Category;
import com.FurnGallery.model.Order;
import com.FurnGallery.model.Product;
import com.FurnGallery.model.UserDtls;
import com.FurnGallery.service.CategoryService;
import com.FurnGallery.service.EmailService;
import com.FurnGallery.service.OrderService;
import com.FurnGallery.service.ProductService;
import com.FurnGallery.service.UserService;

import jakarta.servlet.http.HttpSession;
import com.FurnGallery.model.Review;
import com.FurnGallery.service.ReviewService;
import com.FurnGallery.util.AppConstant;
import org.springframework.data.domain.Page;

@Controller
@RequestMapping("/admin")
public class AdminController {

	
	@Autowired
	private ReviewService reviewService;
	
    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private EmailService emailService;

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("totalProducts", productService.getAllActiveProducts().size());
        model.addAttribute("totalCategories", categoryService.getAllActiveCategories().size());
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("recentProducts", productService.getLatestProducts(0, 5).getContent());
        model.addAttribute("currentPage", "dashboard");
        return "admin/dashboard";
    }

    @GetMapping("/categories")
    public String categories(Model model,
                             @RequestParam(required = false) String query) {

        List<Category> categories;

        if (query != null && !query.isEmpty()) {
            categories = categoryService.searchCategories(query);
            model.addAttribute("searchQuery", query);
        } else {
            categories = categoryService.getAllCategories();
        }

        model.addAttribute("categories", categories);
        model.addAttribute("currentPage", "categories");
        return "admin/categories";
    }

    @GetMapping("/categories/add")
    public String addCategoryForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("currentPage", "categories");
        return "admin/add-category";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@ModelAttribute Category category,
                               @RequestParam("image") MultipartFile image,
                               RedirectAttributes redirectAttributes) {
        try {
            if (categoryService.existsByName(category.getName())) {
                redirectAttributes.addFlashAttribute("errorMsg", "Category name already exists!");
                return "redirect:/admin/categories/add";
            }
            category.setName(category.getName().trim());
            categoryService.saveCategory(category, image);
            redirectAttributes.addFlashAttribute("succMsg", "Category added successfully!");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error saving category: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @GetMapping("/categories/edit/{id}")
    public String editCategoryForm(@PathVariable Integer id, Model model) {
        model.addAttribute("category", categoryService.getCategoryById(id));
        model.addAttribute("currentPage", "categories");
        return "admin/edit-category";
    }

    @PostMapping("/categories/update")
    public String updateCategory(@ModelAttribute Category category,
                                 @RequestParam("image") MultipartFile image,
                                 @RequestParam(value = "isActive", required = false) Boolean isActive,
                                 RedirectAttributes redirectAttributes) {
        try {
            // Handle checkbox properly: if null (unchecked), set to false
            category.setIsActive(isActive != null && isActive);
            System.out.println("Updating Category - ID: " + category.getId() + 
                              ", Name: " + category.getName() + 
                              ", IsActive: " + category.getIsActive());
            
            categoryService.updateCategory(category, image);
            redirectAttributes.addFlashAttribute("succMsg", "Category updated successfully!");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating category: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @GetMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        if (categoryService.deleteCategory(id)) {
            redirectAttributes.addFlashAttribute("succMsg", "Category deleted successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Error deleting category!");
        }
        return "redirect:/admin/categories";
    }

    @GetMapping("/products")
    public String products(Model model,
                           @RequestParam(required = false) String query) {

        List<Product> products;

        if (query != null && !query.isEmpty()) {
            products = productService.searchProducts(query);
            model.addAttribute("searchQuery", query);
        } else {
            products = productService.getAllProducts();
        }

        model.addAttribute("products", products);
        model.addAttribute("currentPage", "products");
        return "admin/products";
    }

    @GetMapping("/products/add")
    public String addProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllActiveCategories());
        model.addAttribute("currentPage", "products");
        return "admin/add-product";
    }

    @PostMapping("/products/save")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam("image") MultipartFile image,
                              @RequestParam(value = "model3d", required = false) MultipartFile model3d,
                              @RequestParam(value = "shippingCharge", defaultValue = "0.0") Double shippingCharge,
                              @RequestParam(value = "isActive", required = false) Boolean isActive,
                              RedirectAttributes redirectAttributes) {
        try {
            product.setShippingCharge(shippingCharge);

            if (isActive == null) {
                product.setIsActive(false);
            } else {
                product.setIsActive(isActive);
            }

            productService.saveProduct(product, image, model3d);
            redirectAttributes.addFlashAttribute("succMsg", "Product added successfully!");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error saving product: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/products/edit/{id}")
    public String editProductForm(@PathVariable Integer id, Model model) {
        Product product = productService.getProductById(id);
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.getAllActiveCategories());
        model.addAttribute("currentPage", "products");
        return "admin/edit-product";
    }

    @PostMapping("/products/update")
    public String updateProduct(@ModelAttribute Product product,
                                @RequestParam("image") MultipartFile image,
                                @RequestParam(value = "model3d", required = false) MultipartFile model3d,
                                @RequestParam(value = "shippingCharge", defaultValue = "0.0") Double shippingCharge,
                                @RequestParam(value = "isActive", required = false) Boolean isActive,
                                RedirectAttributes redirectAttributes) {
        try {
            product.setShippingCharge(shippingCharge);

            if (isActive == null) {
                product.setIsActive(false);
                System.out.println("Setting product to INACTIVE (checkbox unchecked)");
            } else {
                product.setIsActive(isActive);
                System.out.println("Setting product to ACTIVE (checkbox checked)");
            }

            System.out.println("Product ID: " + product.getId() + ", IsActive: " + product.getIsActive());

            productService.updateProduct(product, image, model3d);
            redirectAttributes.addFlashAttribute("succMsg", "Product updated successfully!");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating product: " + e.getMessage());
            e.printStackTrace();
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        if (productService.deleteProduct(id)) {
            redirectAttributes.addFlashAttribute("succMsg", "Product deactivated successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Error deactivating product!");
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/products/restore/{id}")
    public String restoreProduct(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        if (productService.restoreProduct(id)) {
            redirectAttributes.addFlashAttribute("succMsg", "Product restored successfully!");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Error restoring product!");
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/orders")
    public String orders(Model model,
                         @RequestParam(required = false) String status,
                         @RequestParam(required = false) String query) {

        List<Order> orders;

        if (query != null && !query.isEmpty()) {
            orders = orderService.searchOrders(query);
            model.addAttribute("searchQuery", query);
        } else if (status != null && !status.isEmpty()) {
            orders = orderService.getOrdersByStatus(status);
            model.addAttribute("filterStatus", status);
        } else {
            orders = orderService.getAllOrders();
        }

        model.addAttribute("orders", orders);
        model.addAttribute("currentPage", "orders");
        return "admin/orders";
    }

    @GetMapping("/orders/search")
    public String searchOrders(@RequestParam String query, Model model) {
        List<Order> orders = orderService.searchOrders(query);
        model.addAttribute("orders", orders);
        model.addAttribute("searchQuery", query);
        model.addAttribute("currentPage", "orders");
        return "admin/orders";
    }

    @GetMapping("/orders/{id}")
    public String viewOrder(@PathVariable Integer id, Model model) {
        Order order = orderService.getOrderById(id);
        model.addAttribute("order", order);
        model.addAttribute("currentPage", "orders");
        return "admin/order-details";
    }

    @PostMapping("/orders/update-status-form/{id}")
    public String updateOrderStatusForm(@PathVariable Integer id,
                                        @RequestParam String status,
                                        RedirectAttributes redirectAttributes) {
        try {
            Order order = orderService.getOrderById(id);

            if (order != null && "CANCELLED".equals(order.getOrderStatus()) && "USER".equals(order.getCancelledBy())) {
                redirectAttributes.addFlashAttribute("errorMsg",
                        "This order was cancelled by the customer. Admin cannot change its status.");
                return "redirect:/admin/orders/" + id;
            }

            Order updatedOrder = orderService.updateOrderStatus(id, status);

            if ("CANCELLED".equals(status) && updatedOrder != null) {
                updatedOrder.setCancelledBy("ADMIN");
                orderService.updateOrder(updatedOrder);
                emailService.sendOrderCancelledEmail(updatedOrder.getUser(), updatedOrder, "ADMIN");
            }

            if ("CONFIRMED".equals(status) && updatedOrder != null) {
                emailService.sendOrderConfirmationEmail(updatedOrder.getUser(), updatedOrder);
            }

            redirectAttributes.addFlashAttribute("successMsg", "Status updated to " + status);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating status: " + e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    @PostMapping("/orders/update-status/{id}")
    @ResponseBody
    public Map<String, String> updateOrderStatus(@PathVariable Integer id, @RequestParam String status) {
        Map<String, String> response = new HashMap<>();
        try {
            Order order = orderService.getOrderById(id);

            if (order != null && "CANCELLED".equals(order.getOrderStatus()) && "USER".equals(order.getCancelledBy())) {
                response.put("success", "false");
                response.put("message", "Order was cancelled by customer");
                return response;
            }

            Order updatedOrder = orderService.updateOrderStatus(id, status);

            if ("CANCELLED".equals(status) && updatedOrder != null) {
                updatedOrder.setCancelledBy("ADMIN");
                orderService.updateOrder(updatedOrder);
            }

            response.put("success", "true");
            response.put("message", "Status updated to " + status);
        } catch (Exception e) {
            response.put("success", "false");
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping("/users")
    public String users(Model model,
                        @RequestParam(required = false) String query) {

        List<UserDtls> users;

        if (query != null && !query.isEmpty()) {
            users = userService.searchUsers(query);
            model.addAttribute("searchQuery", query);
        } else {
            users = userService.getAllUsers();
        }

        model.addAttribute("users", users);
        model.addAttribute("currentPage", "users");
        return "admin/users";
    }

    @GetMapping("/users/edit/{id}")
    public String editUserForm(@PathVariable Integer id, Model model) {
        UserDtls user = userService.getUserById(id);
        model.addAttribute("user", user);
        model.addAttribute("currentPage", "users");
        return "admin/edit-user";
    }

    @PostMapping("/users/update")
    public String updateUser(@ModelAttribute UserDtls user, 
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            UserDtls currentAdmin = (UserDtls) session.getAttribute("user");
            
            if (currentAdmin == null) {
                redirectAttributes.addFlashAttribute("errorMsg", "Session expired. Please login again.");
                return "redirect:/signin";
            }
            
            UserDtls existingUser = userService.getUserById(user.getId());
            
            if (existingUser == null) {
                redirectAttributes.addFlashAttribute("errorMsg", "User not found!");
                return "redirect:/admin/users";
            }
            
            String oldRole = existingUser.getRole();
            String newRole = user.getRole();
            
            boolean isSelfUpdate = currentAdmin.getId().equals(user.getId());
            boolean isDemotingSelf = isSelfUpdate && 
                                      AppConstant.ROLE_ADMIN.equals(oldRole) && 
                                      !AppConstant.ROLE_ADMIN.equals(newRole);
            
            if (isDemotingSelf) {
                redirectAttributes.addFlashAttribute("errorMsg", 
                    "❌ You cannot demote your own admin account!");
                return "redirect:/admin/users/edit/" + user.getId();
            }
            
            if (AppConstant.ROLE_ADMIN.equals(oldRole) && !AppConstant.ROLE_ADMIN.equals(newRole)) {
                long adminCount = userService.countAdmins();
                
                if (adminCount <= 1) {
                    redirectAttributes.addFlashAttribute("errorMsg", 
                        "❌ Cannot demote the last admin!");
                    return "redirect:/admin/users/edit/" + user.getId();
                }
            }
            
            UserDtls updatedUser = userService.updateUser(user);
            
            if (isSelfUpdate && AppConstant.ROLE_ADMIN.equals(updatedUser.getRole())) {
                session.setAttribute("user", updatedUser);
            }
            
            if (!oldRole.equals(newRole)) {
                if (AppConstant.ROLE_ADMIN.equals(newRole)) {
                    redirectAttributes.addFlashAttribute("succMsg", "✅ User promoted to Administrator!");
                } else {
                    redirectAttributes.addFlashAttribute("succMsg", "✅ User demoted to Regular User.");
                }
            } else {
                redirectAttributes.addFlashAttribute("succMsg", "User updated successfully!");
            }
            
        } catch (Exception e) {
            System.err.println("Error updating user: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating user: " + e.getMessage());
        }
        
        return "redirect:/admin/users";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
        System.out.println("=== DELETE USER CALLED ===");
        System.out.println("User ID to delete: " + id);

        try {
            UserDtls currentAdmin = (UserDtls) session.getAttribute("user");
            UserDtls user = userService.getUserById(id);
            
            if (user == null) {
                System.out.println("User not found with ID: " + id);
                redirectAttributes.addFlashAttribute("errorMsg", "User not found!");
                return "redirect:/admin/users";
            }
            
            if (currentAdmin.getId().equals(user.getId())) {
                redirectAttributes.addFlashAttribute("errorMsg", "❌ You cannot delete your own account!");
                return "redirect:/admin/users";
            }

            System.out.println("Found user: " + user.getEmail());
            userService.deleteUser(id);
            System.out.println("User deleted successfully!");
            redirectAttributes.addFlashAttribute("succMsg", "User deleted successfully!");

        } catch (Exception e) {
            System.out.println("ERROR deleting user: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMsg", "Error deleting user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/users/toggle-status/{id}")
    public String toggleUserStatus(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            UserDtls user = userService.getUserById(id);
            if (user != null) {
                user.setIsEnable(!user.getIsEnable());
                userService.updateUser(user);
                redirectAttributes.addFlashAttribute("succMsg",
                        "User " + (user.getIsEnable() ? "enabled" : "disabled") + " successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating user status: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/users/toggle-lock/{id}")
    public String toggleUserLock(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            UserDtls user = userService.getUserById(id);
            if (user != null) {
                user.setAccountNonLocked(!user.getAccountNonLocked());
                userService.updateUser(user);
                redirectAttributes.addFlashAttribute("succMsg",
                        "User " + (user.getAccountNonLocked() ? "unlocked" : "locked") + " successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating user lock status: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/clear-messages")
    @ResponseBody
    public Map<String, String> clearMessages(HttpSession session) {
        session.removeAttribute("succMsg");
        session.removeAttribute("errorMsg");
        Map<String, String> response = new HashMap<>();
        response.put("success", "true");
        return response;
    }
    
    // ========== REVIEW MANAGEMENT ENDPOINTS ==========

    @GetMapping("/reviews")
    public String manageReviews(Model model,
                                @RequestParam(required = false) String query,
                                @RequestParam(defaultValue = "0") Integer pageNo,
                                @RequestParam(defaultValue = "20") Integer pageSize,
                                HttpSession session) {
        
        Page<Review> reviewsPage;
        long totalReviews;
        Map<String, Object> stats;
        
        try {
            if (query != null && !query.isEmpty()) {
                reviewsPage = reviewService.searchReviewsPagination(query, pageNo, pageSize);
                totalReviews = reviewsPage.getTotalElements();
                model.addAttribute("searchQuery", query);
            } else {
                reviewsPage = reviewService.getAllReviewsPagination(pageNo, pageSize);
                totalReviews = reviewService.getTotalReviewCount();
            }
            
            stats = reviewService.getReviewStats();
            
            model.addAttribute("reviews", reviewsPage.getContent());
            model.addAttribute("totalReviews", totalReviews);
            model.addAttribute("currentPage", "reviews");
            model.addAttribute("currentPageNo", pageNo);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("totalPages", reviewsPage.getTotalPages());
            model.addAttribute("stats", stats);
            
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("errorMsg", "Error loading reviews: " + e.getMessage());
        }
        
        return "admin/reviews";
    }

    @PostMapping("/reviews/update")
    public String updateReview(@RequestParam Integer id,
                               @RequestParam Integer rating,
                               @RequestParam String comment,
                               RedirectAttributes redirectAttributes) {
        try {
            reviewService.updateReviewByAdmin(id, rating, comment);
            redirectAttributes.addFlashAttribute("succMsg", "Review updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error updating review: " + e.getMessage());
        }
        return "redirect:/admin/reviews";
    }

    @GetMapping("/reviews/delete/{id}")
    public String deleteReview(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            reviewService.deleteReviewByAdmin(id);
            redirectAttributes.addFlashAttribute("succMsg", "Review deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error deleting review: " + e.getMessage());
        }
        return "redirect:/admin/reviews";
    }

    @GetMapping("/reviews/edit/{id}")
    @ResponseBody
    public Review getReviewForEdit(@PathVariable Integer id) {
        return reviewService.getReviewById(id);
    }

    // ========== CATEGORY MANAGEMENT ENDPOINTS ==========

    @GetMapping("/categories/toggle/{id}")
    public String toggleCategoryStatus(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            Category category = categoryService.getCategoryById(id);
            if (category != null) {
                boolean currentStatus = category.getIsActive() != null ? category.getIsActive() : false;
                boolean newStatus = !currentStatus;
                
                System.out.println("Toggling Category ID: " + id);
                System.out.println("Current Status: " + currentStatus);
                System.out.println("New Status: " + newStatus);
                
                category.setIsActive(newStatus);
                Category saved = categoryService.updateCategory(category, null);
                
                System.out.println("Saved Category - IsActive: " + saved.getIsActive());
                
                String status = newStatus ? "activated" : "deactivated";
                redirectAttributes.addFlashAttribute("succMsg", "Category '" + category.getName() + "' " + status + " successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Category not found!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error toggling category status: " + e.getMessage());
            e.printStackTrace();
        }
        return "redirect:/admin/categories";
    }

    @GetMapping("/categories/force-active/{id}")
    public String forceActivateCategory(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            Category category = categoryService.getCategoryById(id);
            if (category != null) {
                category.setIsActive(true);
                categoryService.updateCategory(category, null);
                redirectAttributes.addFlashAttribute("succMsg", "Category '" + category.getName() + "' activated successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Category not found!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error activating category: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @GetMapping("/categories/force-deactivate/{id}")
    public String forceDeactivateCategory(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            Category category = categoryService.getCategoryById(id);
            if (category != null) {
                category.setIsActive(false);
                categoryService.updateCategory(category, null);
                redirectAttributes.addFlashAttribute("succMsg", "Category '" + category.getName() + "' deactivated successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Category not found!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error deactivating category: " + e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @GetMapping("/categories/debug")
    @ResponseBody
    public Map<String, Object> debugCategories() {
        Map<String, Object> debug = new HashMap<>();
        List<Category> allCategories = categoryService.getAllCategories();
        List<Category> activeCategories = categoryService.getAllActiveCategories();
        
        debug.put("totalCategories", allCategories.size());
        debug.put("activeCategories", activeCategories.size());
        debug.put("allCategories", allCategories);
        debug.put("activeCategoriesList", activeCategories);
        
        Map<String, Long> productCounts = new HashMap<>();
        for (Category cat : allCategories) {
            long count = productService.getProductsByCategory(cat.getName()).size();
            productCounts.put(cat.getName(), count);
        }
        debug.put("productCountsPerCategory", productCounts);
        
        return debug;
    }
}