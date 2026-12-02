// count-updater.js - Shared functions for updating cart and wishlist counts

function updateCartCount() {
    fetch('/cart/count')
        .then(response => response.json())
        .then(data => {
            const count = data.count || 0;
            
            // Update all cart count elements
            const cartCountElements = document.querySelectorAll('.cart-count, .cart-badge, #cartCount');
            cartCountElements.forEach(el => {
                el.textContent = count;
                el.style.display = count > 0 ? 'inline-block' : 'none';
            });
            
            // Also update session cart count in navbar
            const navbarCartCount = document.getElementById('cartCount');
            if (navbarCartCount) {
                navbarCartCount.textContent = count;
                navbarCartCount.style.display = count > 0 ? 'inline-block' : 'none';
            }
        })
        .catch(error => console.error('Error updating cart count:', error));
}

function updateWishlistCount() {
    fetch('/wishlist/count')
        .then(response => response.json())
        .then(data => {
            const count = data.count || 0;
            
            // Update all wishlist count elements
            const wishlistCountElements = document.querySelectorAll('.wishlist-count, .wishlist-badge, #wishlistCount');
            wishlistCountElements.forEach(el => {
                el.textContent = count;
                el.style.display = count > 0 ? 'inline-block' : 'none';
            });
            
            // Update navbar wishlist count
            const navbarWishlistCount = document.getElementById('wishlistCount');
            if (navbarWishlistCount) {
                navbarWishlistCount.textContent = count;
                navbarWishlistCount.style.display = count > 0 ? 'inline-block' : 'none';
            }
        })
        .catch(error => console.error('Error updating wishlist count:', error));
}

function updateAllCounts() {
    updateCartCount();
    updateWishlistCount();
}

// Update counts when page loads
document.addEventListener('DOMContentLoaded', function () {
    updateAllCounts();
});

// Update counts when page becomes visible (user returns to tab)
document.addEventListener('visibilitychange', function () {
    if (!document.hidden) {
        updateAllCounts();
    }
});

// Update counts after any AJAX operation that might change cart/wishlist
document.addEventListener('cartUpdated', function() {
    updateCartCount();
});

document.addEventListener('wishlistUpdated', function() {
    updateWishlistCount();
});

// Also update counts when navigating with browser back/forward
window.addEventListener('popstate', function() {
    updateAllCounts();
});

// Update counts every 30 seconds as a fallback
setInterval(updateAllCounts, 30000);

// Make functions globally available
window.updateCartCount = updateCartCount;
window.updateWishlistCount = updateWishlistCount;
window.updateAllCounts = updateAllCounts;