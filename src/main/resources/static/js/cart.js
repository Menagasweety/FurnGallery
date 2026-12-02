// cart.js - Shared cart functions for all pages

// Add to cart function - takes button element
function addToCart(button) {
    const productId = button.getAttribute('data-product-id');
    const btnText = button.querySelector('.btn-text');
    const spinner = button.querySelector('.loading-spinner');
    
    // Check if there's a quantity input nearby
    let quantity = 1;
    const quantityInput = document.getElementById('quantity');
    if (quantityInput) {
        quantity = parseInt(quantityInput.value, 10) || 1;
    }
    
    // Show loading state
    button.disabled = true;
    if (btnText) btnText.style.display = 'none';
    if (spinner) spinner.style.display = 'inline-block';
    
    fetch('/cart/add', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: 'productId=' + encodeURIComponent(productId) + '&quantity=' + encodeURIComponent(quantity)
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            if (typeof showToast === 'function') {
                showToast('Added to Cart!', 'Product has been added to your cart.', 'success');
            }
            
            // Update cart count
            if (typeof updateCartCount === 'function') {
                updateCartCount();
            } else {
                fetchCartCount();
            }
            
            // Dispatch event for navbar update
            document.dispatchEvent(new CustomEvent('cartUpdated'));
        } else {
            throw new Error(data.message || 'Failed to add to cart');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        if (typeof showToast === 'function') {
            showToast('Error!', error.message || 'Failed to add to cart', 'error');
        }
    })
    .finally(() => {
        // Reset button state
        button.disabled = false;
        if (btnText) btnText.style.display = 'inline';
        if (spinner) spinner.style.display = 'none';
    });
}

// Legacy function for backward compatibility
function addToCartById(productId, quantity = 1) {
    const button = document.querySelector(`[data-product-id="${productId}"]`);
    if (button) {
        addToCart(button);
    } else {
        // If button not found, create a temporary one
        const tempButton = document.createElement('button');
        tempButton.setAttribute('data-product-id', productId);
        addToCart(tempButton);
    }
}

function updateQuantity(cartKey, quantity, button) {
    if (quantity < 1) return;
    
    const btnText = button ? button.querySelector('.btn-text') : null;
    const spinner = button ? button.querySelector('.loading-spinner') : null;
    
    if (btnText) btnText.style.display = 'none';
    if (spinner) spinner.style.display = 'inline-block';
    
    fetch('/cart/update', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: 'cartKey=' + encodeURIComponent(cartKey) + '&quantity=' + encodeURIComponent(quantity)
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            location.reload();
        } else {
            if (typeof showToast === 'function') {
                showToast('Error!', data.message || 'Failed to update quantity', 'error');
            }
        }
    })
    .catch(error => {
        console.error('Error:', error);
        if (typeof showToast === 'function') {
            showToast('Error!', 'Failed to update quantity', 'error');
        }
    })
    .finally(() => {
        if (btnText) btnText.style.display = 'inline';
        if (spinner) spinner.style.display = 'none';
    });
}

function removeFromCart(cartKey) {
    if (confirm('Remove this item from cart?')) {
        fetch('/cart/remove', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: 'cartKey=' + encodeURIComponent(cartKey)
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                if (typeof updateCartCount === 'function') {
                    updateCartCount();
                }
                location.reload();
            } else {
                if (typeof showToast === 'function') {
                    showToast('Error!', data.message || 'Failed to remove item', 'error');
                }
            }
        })
        .catch(error => {
            console.error('Error:', error);
            if (typeof showToast === 'function') {
                showToast('Error!', 'Failed to remove item', 'error');
            }
        });
    }
}

// Fetch and update cart count
function fetchCartCount() {
    fetch('/cart/count')
        .then(response => response.json())
        .then(data => {
            updateCartCountDisplay(data.count);
        })
        .catch(error => console.error('Error updating cart count:', error));
}

// Update cart count display
function updateCartCountDisplay(count) {
    const cartCountElements = document.querySelectorAll('.cart-count');
    cartCountElements.forEach(el => {
        el.textContent = count;
        if (count > 0) {
            el.style.display = 'flex';
        } else {
            el.style.display = 'none';
        }
    });
    
    // Also update any elements with class 'cart-badge'
    const cartBadges = document.querySelectorAll('.cart-badge');
    cartBadges.forEach(el => {
        el.textContent = count;
        el.style.display = count > 0 ? 'inline-block' : 'none';
    });
}

// Make functions globally available
window.updateCartCount = fetchCartCount;