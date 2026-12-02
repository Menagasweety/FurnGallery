// wishlist.js - Shared wishlist functions for all pages

// Global toast functions (if not already defined)
if (typeof showToast !== 'function') {
    window.showToast = function(title, message, type = 'success') {
        const toast = document.getElementById('toastNotification');
        if (!toast) return;
        
        const toastTitle = document.getElementById('toastTitle');
        const toastMessage = document.getElementById('toastMessage');
        const toastIcon = toast.querySelector('.toast-icon i');
        
        // Clear previous timeout
        if (window.toastTimeout) {
            clearTimeout(window.toastTimeout);
        }
        
        // Update toast content
        toastTitle.textContent = title;
        toastMessage.textContent = message;
        
        // Update icon and class based on type
        let iconClass = 'fas fa-check-circle';
        let toastClass = 'toast-notification toast-success';
        
        if (type === 'error') {
            iconClass = 'fas fa-exclamation-circle';
            toastClass = 'toast-notification toast-error';
        } else if (type === 'warning') {
            iconClass = 'fas fa-exclamation-triangle';
            toastClass = 'toast-notification toast-warning';
        } else if (type === 'info') {
            iconClass = 'fas fa-info-circle';
            toastClass = 'toast-notification toast-info';
        }
        
        toastIcon.className = iconClass;
        toast.className = toastClass + ' show';
        
        // Auto hide after 3 seconds
        window.toastTimeout = setTimeout(() => {
            hideToast();
        }, 3000);
    };
    
    window.hideToast = function() {
        const toast = document.getElementById('toastNotification');
        if (toast) {
            toast.classList.remove('show');
        }
        if (window.toastTimeout) {
            clearTimeout(window.toastTimeout);
        }
    };
}

// Toggle wishlist function - takes button element
function toggleWishlist(button) {
    const productId = button.getAttribute('data-product-id');
    const btnText = button.querySelector('.btn-text');
    const spinner = button.querySelector('.loading-spinner');
    const isActive = button.classList.contains('active');
    
    console.log('Toggling wishlist for product:', productId, 'Current active state:', isActive);
    
    // Show loading state
    button.disabled = true;
    if (btnText) btnText.style.display = 'none';
    if (spinner) spinner.style.display = 'inline-block';
    
    const url = '/wishlist/add/' + productId;
    
    fetch(url, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        }
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('Server returned ' + response.status);
        }
        return response.json();
    })
    .then(data => {
        if (data.success) {
            // Update button state based on response
            if (data.inWishlist) {
                // Product is now in wishlist
                button.classList.add('active');
                const icon = button.querySelector('i');
                if (icon) {
                    icon.className = 'fas fa-heart';
                }
                button.setAttribute('data-tooltip', 'Remove from Wishlist');
                showToast('Added to Wishlist!', 'Product saved to your wishlist', 'success');
            } else {
                // Product is now removed from wishlist
                button.classList.remove('active');
                const icon = button.querySelector('i');
                if (icon) {
                    icon.className = 'far fa-heart';
                }
                button.setAttribute('data-tooltip', 'Add to Wishlist');
                showToast('Removed', 'Product removed from wishlist', 'info');
            }
            
            // Update wishlist count
            if (data.wishlistCount !== undefined) {
                updateWishlistCountDisplay(data.wishlistCount);
            } else {
                fetchWishlistCount();
            }
            
            // Dispatch event for navbar update
            document.dispatchEvent(new CustomEvent('wishlistUpdated'));
        } else {
            // Check if login is required
            if (data.loginRequired) {
                showToast('Login Required', 'Please login to save items', 'warning');
                setTimeout(() => {
                    window.location.href = '/signin';
                }, 2000);
            } else {
                throw new Error(data.message || 'Failed to update wishlist');
            }
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showToast('Error!', error.message || 'Failed to update wishlist', 'error');
    })
    .finally(() => {
        // Reset button state
        button.disabled = false;
        if (btnText) btnText.style.display = 'inline';
        if (spinner) spinner.style.display = 'none';
    });
}

// Legacy function for backward compatibility (if called with productId)
function toggleWishlistById(productId) {
    const button = document.getElementById('wishlist-btn-' + productId);
    if (button) {
        toggleWishlist(button);
    } else {
        console.error('Button not found for product:', productId);
    }
}

// Move to cart function (for wishlist page)
function moveToCart(button) {
    const wishlistId = button.getAttribute('data-wishlist-id');
    const productId = button.getAttribute('data-product-id');
    const cardElement = button.closest('.wishlist-card');
    const btnText = button.querySelector('.btn-text');
    const spinner = button.querySelector('.loading-spinner');
    
    // Show loading state
    button.disabled = true;
    if (btnText) btnText.style.display = 'none';
    if (spinner) spinner.style.display = 'inline-block';
    
    // Add to cart first
    fetch('/cart/add', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: 'productId=' + encodeURIComponent(productId) + '&quantity=1'
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            // Then remove from wishlist
            return fetch('/wishlist/remove/' + wishlistId, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                }
            })
            .then(removeResponse => {
                if (!removeResponse.ok) {
                    throw new Error('Failed to remove from wishlist');
                }
                
                // Update UI
                if (cardElement) cardElement.remove();
                
                // Update wishlist count display
                const countElement = document.querySelector('.wishlist-count');
                if (countElement) {
                    const currentCount = parseInt(countElement.textContent.replace(/\D/g, '')) || 0;
                    const newCount = currentCount - 1;
                    countElement.textContent = 'Total items: ' + newCount;
                    
                    // If wishlist becomes empty, show empty state
                    if (newCount === 0) {
                        location.reload();
                    }
                }
                
                showToast('Success!', 'Item moved to cart successfully!', 'success');
                
                // Update counts
                document.dispatchEvent(new CustomEvent('cartUpdated'));
                document.dispatchEvent(new CustomEvent('wishlistUpdated'));
            });
        } else {
            throw new Error(data.message || 'Failed to add to cart');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        showToast('Error!', error.message || 'Failed to move item to cart', 'error');
        
        // Reset button state
        button.disabled = false;
        if (btnText) btnText.style.display = 'inline';
        if (spinner) spinner.style.display = 'none';
    });
}

// Fetch and update wishlist count
function fetchWishlistCount() {
    fetch('/wishlist/count')
        .then(response => response.json())
        .then(data => {
            updateWishlistCountDisplay(data.count);
        })
        .catch(error => console.error('Error updating wishlist count:', error));
}

// Update wishlist count display
function updateWishlistCountDisplay(count) {
    const wishlistCountElements = document.querySelectorAll('.wishlist-count');
    wishlistCountElements.forEach(el => {
        if (el.id === 'wishlistCount') {
            el.textContent = count;
            el.style.display = count > 0 ? 'inline-block' : 'none';
        } else {
            el.textContent = 'Total items: ' + count;
        }
    });
    
    // Also update any elements with class 'wishlist-badge'
    const wishlistBadges = document.querySelectorAll('.wishlist-badge');
    wishlistBadges.forEach(el => {
        el.textContent = count;
        el.style.display = count > 0 ? 'inline-block' : 'none';
    });
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', function() {
    fetchWishlistCount();
});