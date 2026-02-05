// GreenCart Enhanced JavaScript
// Toast notification system
class ToastManager {
    constructor() {
        this.container = this.createContainer();
    }

    createContainer() {
        let container = document.getElementById('toast-container');
        if (!container) {
            container = document.createElement('div');
            container.id = 'toast-container';
            container.className = 'toast-container';
            document.body.appendChild(container);
        }
        return container;
    }

    show(message, type = 'success', duration = 3000) {
        const toast = document.createElement('div');
        toast.className = `custom-toast alert alert-${type}`;
        
        const icon = type === 'success' ? '✓' : type === 'danger' ? '✗' : 'ℹ';
        toast.innerHTML = `
            <strong>${icon}</strong> ${message}
            <button type="button" class="btn-close float-end" onclick="this.parentElement.remove()"></button>
        `;
        
        this.container.appendChild(toast);
        
        setTimeout(() => {
            toast.style.animation = 'slideOut 0.3s ease';
            setTimeout(() => toast.remove(), 300);
        }, duration);
    }
}

const toast = new ToastManager();

// Add to cart with animation
function addToCart(productId, button) {
    const originalText = button.innerHTML;
    button.disabled = true;
    button.innerHTML = '<span class="spinner"></span> Adding...';
    
    // Get CSRF token from meta tag or cookie
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.content || 
                     document.querySelector('input[name="_csrf"]')?.value ||
                     getCookie('XSRF-TOKEN');
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content || 'X-CSRF-TOKEN';
    
    const headers = {
        'Content-Type': 'application/x-www-form-urlencoded',
    };
    
    // Add CSRF token to headers if available
    if (csrfToken) {
        headers[csrfHeader] = csrfToken;
    }
    
    fetch('/cart/add', {
        method: 'POST',
        headers: headers,
        body: `productId=${productId}`
    })
    .then(response => {
        // Handle JSON response
        if (response.ok) {
            return response.json();
        } else if (response.status === 401) {
            throw new Error('AUTH_REQUIRED');
        } else {
            throw new Error('Failed to add to cart');
        }
    })
    .then(data => {
        if (data.status === 'success') {
            button.innerHTML = '✓ Added!';
            button.classList.remove('btn-success');
            button.classList.add('btn-primary');
            toast.show(data.message || 'Product added to cart!', 'success');
            
            // Animate cart icon
            animateCartIcon();
            
            setTimeout(() => {
                button.innerHTML = originalText;
                button.classList.remove('btn-primary');
                button.classList.add('btn-success');
                button.disabled = false;
            }, 2000);
        } else {
            throw new Error(data.message || 'Failed to add to cart');
        }
    })
    .catch(error => {
        button.innerHTML = originalText;
        button.disabled = false;
        
        if (error.message === 'AUTH_REQUIRED') {
            toast.show('Please login to add items to cart', 'warning', 4000);
            setTimeout(() => {
                window.location.href = '/login';
            }, 1500);
        } else {
            toast.show(error.message || 'Failed to add to cart. Please try again.', 'danger');
        }
    });
    
    return false;
}

// Animate cart icon in navbar
function animateCartIcon() {
    const cartLink = document.querySelector('a[href="/cart"]');
    if (cartLink) {
        cartLink.style.transform = 'scale(1.3)';
        cartLink.style.color = '#ffc107';
        setTimeout(() => {
            cartLink.style.transform = 'scale(1)';
            cartLink.style.color = '';
        }, 300);
    }
}

// Remove from cart with confirmation
function removeFromCart(cartItemId, button) {
    if (!confirm('Remove this item from cart?')) {
        return false;
    }
    
    const row = button.closest('tr');
    row.style.animation = 'fadeOut 0.3s ease';
    
    fetch('/cart/remove', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: `cartItemId=${cartItemId}`
    })
    .then(response => {
        if (response.ok) {
            setTimeout(() => {
                location.reload();
            }, 300);
        } else {
            throw new Error('Failed to remove from cart');
        }
    })
    .catch(error => {
        row.style.animation = '';
        toast.show('Failed to remove item. Please try again.', 'danger');
    });
    
    return false;
}

// Delete product with confirmation
function deleteProduct(productId, button) {
    if (!confirm('Are you sure you want to delete this product? This action cannot be undone.')) {
        return false;
    }
    
    const row = button.closest('tr');
    row.style.animation = 'fadeOut 0.3s ease';
    
    return true;
}

// Checkout validation
function validateCheckout(form) {
    const deliveryMethod = form.querySelector('[name="deliveryMethod"]');
    if (!deliveryMethod || !deliveryMethod.value) {
        toast.show('Please select a delivery method', 'warning');
        deliveryMethod.focus();
        return false;
    }
    
    const button = form.querySelector('button[type="submit"]');
    button.disabled = true;
    button.innerHTML = '<span class="spinner"></span> Processing...';
    
    return true;
}

// Calculate real-time carbon footprint (client-side estimation)
function updateCarbonEstimate() {
    const deliveryMethod = document.querySelector('[name="deliveryMethod"]');
    const carbonDisplay = document.querySelector('.carbon-display');
    
    if (!deliveryMethod || !carbonDisplay) return;
    
    deliveryMethod.addEventListener('change', function() {
        const baseCarbon = parseFloat(carbonDisplay.dataset.baseCarbon || 0);
        let multiplier = 1.0;
        
        if (this.value === 'COMMUNITY_PICKUP') {
            multiplier = 0.7; // 30% reduction for community pickup
        }
        
        const newCarbon = (baseCarbon * multiplier).toFixed(2);
        const carbonValue = carbonDisplay.querySelector('.carbon-value');
        
        if (carbonValue) {
            carbonValue.style.animation = 'pulse 0.5s';
            setTimeout(() => {
                carbonValue.textContent = newCarbon;
                carbonValue.style.animation = '';
            }, 250);
        }
    });
}

// Smooth scroll for navigation
document.querySelectorAll('a[href^="#"]').forEach(anchor => {
    anchor.addEventListener('click', function (e) {
        e.preventDefault();
        const target = document.querySelector(this.getAttribute('href'));
        if (target) {
            target.scrollIntoView({
                behavior: 'smooth',
                block: 'start'
            });
        }
    });
});

// Add fade-in animation to cards on scroll
function animateOnScroll() {
    const cards = document.querySelectorAll('.card');
    
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('fade-in');
                observer.unobserve(entry.target);
            }
        });
    }, {
        threshold: 0.1
    });
    
    cards.forEach(card => {
        observer.observe(card);
    });
}

// Product search/filter
function setupProductFilter() {
    const searchInput = document.getElementById('product-search');
    if (!searchInput) return;
    
    searchInput.addEventListener('input', function() {
        const filter = this.value.toLowerCase();
        const products = document.querySelectorAll('.product-card');
        
        products.forEach(product => {
            const name = product.querySelector('.card-title')?.textContent.toLowerCase() || '';
            const description = product.querySelector('.card-text')?.textContent.toLowerCase() || '';
            const tags = product.querySelector('.product-tags')?.textContent.toLowerCase() || '';
            
            if (name.includes(filter) || description.includes(filter) || tags.includes(filter)) {
                product.style.display = '';
                product.style.animation = 'fadeIn 0.3s';
            } else {
                product.style.display = 'none';
            }
        });
    });
}

// Quantity selector for products
function createQuantitySelector() {
    const quantityInputs = document.querySelectorAll('.quantity-input');
    
    quantityInputs.forEach(input => {
        const wrapper = document.createElement('div');
        wrapper.className = 'quantity-selector';
        
        const decreaseBtn = document.createElement('button');
        decreaseBtn.innerHTML = '-';
        decreaseBtn.onclick = function() {
            const current = parseInt(input.value) || 1;
            if (current > 1) {
                input.value = current - 1;
            }
        };
        
        const increaseBtn = document.createElement('button');
        increaseBtn.innerHTML = '+';
        increaseBtn.onclick = function() {
            const current = parseInt(input.value) || 1;
            const max = parseInt(input.max) || 100;
            if (current < max) {
                input.value = current + 1;
            }
        };
        
        input.parentNode.insertBefore(wrapper, input);
        wrapper.appendChild(decreaseBtn);
        wrapper.appendChild(input);
        wrapper.appendChild(increaseBtn);
    });
}

// Eco-points counter animation
function animateEcoPoints() {
    const ecoPointsElements = document.querySelectorAll('.eco-points-value');
    
    ecoPointsElements.forEach(element => {
        const target = parseInt(element.textContent) || 0;
        let current = 0;
        const increment = target / 50;
        const duration = 1000;
        const stepTime = duration / 50;
        
        const timer = setInterval(() => {
            current += increment;
            if (current >= target) {
                element.textContent = Math.round(target);
                clearInterval(timer);
            } else {
                element.textContent = Math.round(current);
            }
        }, stepTime);
    });
}

// Form validation with visual feedback
function enhanceFormValidation() {
    const forms = document.querySelectorAll('form');
    
    forms.forEach(form => {
        form.addEventListener('submit', function(e) {
            const inputs = form.querySelectorAll('input[required], select[required], textarea[required]');
            let isValid = true;
            
            inputs.forEach(input => {
                if (!input.value.trim()) {
                    isValid = false;
                    input.style.borderColor = 'var(--danger-red)';
                    input.style.animation = 'shake 0.5s';
                    
                    setTimeout(() => {
                        input.style.animation = '';
                    }, 500);
                } else {
                    input.style.borderColor = 'var(--primary-green)';
                }
            });
            
            if (!isValid) {
                e.preventDefault();
                toast.show('Please fill in all required fields', 'warning');
            }
        });
        
        // Remove error styling on input
        form.querySelectorAll('input, select, textarea').forEach(input => {
            input.addEventListener('input', function() {
                this.style.borderColor = '';
            });
        });
    });
}

// Add shake animation
const shakeKeyframes = `
    @keyframes shake {
        0%, 100% { transform: translateX(0); }
        10%, 30%, 50%, 70%, 90% { transform: translateX(-5px); }
        20%, 40%, 60%, 80% { transform: translateX(5px); }
    }
`;
const style = document.createElement('style');
style.textContent = shakeKeyframes;
document.head.appendChild(style);

// Add fadeOut animation
const fadeOutKeyframes = `
    @keyframes fadeOut {
        from {
            opacity: 1;
            transform: scale(1);
        }
        to {
            opacity: 0;
            transform: scale(0.9);
        }
    }
`;
const fadeOutStyle = document.createElement('style');
fadeOutStyle.textContent = fadeOutKeyframes;
document.head.appendChild(fadeOutStyle);

// Back to top button
function createBackToTopButton() {
    const button = document.createElement('button');
    button.className = 'fab';
    button.innerHTML = '↑';
    button.title = 'Back to top';
    button.style.display = 'none';
    
    button.onclick = function() {
        window.scrollTo({
            top: 0,
            behavior: 'smooth'
        });
    };
    
    document.body.appendChild(button);
    
    window.addEventListener('scroll', function() {
        if (window.scrollY > 300) {
            button.style.display = 'flex';
        } else {
            button.style.display = 'none';
        }
    });
}

// Product image placeholder with emoji
function addProductImagePlaceholders() {
    const productImages = document.querySelectorAll('.product-image');
    const emojis = ['🥬', '♻️', '☕', '🌱', '🌾', '🥑', '🍃', '🌿'];
    
    productImages.forEach((img, index) => {
        if (!img.querySelector('span')) {
            const emoji = document.createElement('span');
            emoji.textContent = emojis[index % emojis.length];
            emoji.style.fontSize = '4rem';
            img.appendChild(emoji);
        }
    });
}

// Loading overlay for page transitions
function showLoadingOverlay() {
    const overlay = document.createElement('div');
    overlay.id = 'loading-overlay';
    overlay.style.cssText = `
        position: fixed;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(255,255,255,0.9);
        display: flex;
        align-items: center;
        justify-content: center;
        z-index: 9999;
        animation: fadeIn 0.3s;
    `;
    overlay.innerHTML = `
        <div style="text-align: center;">
            <div style="width: 50px; height: 50px; border: 5px solid #e9ecef; border-top: 5px solid var(--primary-green); border-radius: 50%; animation: spin 1s linear infinite; margin: 0 auto 1rem;"></div>
            <p style="color: var(--primary-green); font-weight: 600;">Loading...</p>
        </div>
    `;
    document.body.appendChild(overlay);
}

function hideLoadingOverlay() {
    const overlay = document.getElementById('loading-overlay');
    if (overlay) {
        overlay.style.animation = 'fadeOut 0.3s';
        setTimeout(() => overlay.remove(), 300);
    }
}

// Initialize all enhancements when DOM is ready
document.addEventListener('DOMContentLoaded', function() {
    // Add ripple effect to all buttons
    document.querySelectorAll('.btn').forEach(btn => {
        if (!btn.classList.contains('ripple')) {
            btn.classList.add('ripple');
        }
    });
    
    // Initialize features
    animateOnScroll();
    setupProductFilter();
    createQuantitySelector();
    animateEcoPoints();
    enhanceFormValidation();
    createBackToTopButton();
    addProductImagePlaceholders();
    updateCarbonEstimate();
    
    // Hide loading overlay if present
    hideLoadingOverlay();
    
    console.log('🌿 GreenCart enhanced UI loaded successfully!');
});

// Show loading overlay on page unload (for navigation)
window.addEventListener('beforeunload', function() {
    showLoadingOverlay();
});

// Prevent multiple form submissions
document.querySelectorAll('form').forEach(form => {
    form.addEventListener('submit', function() {
        const submitBtn = this.querySelector('button[type="submit"]');
        if (submitBtn && !submitBtn.disabled) {
            setTimeout(() => {
                submitBtn.disabled = true;
            }, 0);
        }
    });
});

// Utility function to get cookie value by name
function getCookie(name) {
    const value = `; ${document.cookie}`;
    const parts = value.split(`; ${name}=`);
    if (parts.length === 2) return parts.pop().split(';').shift();
    return null;
}
