// DOM Content Loaded Event
document.addEventListener('DOMContentLoaded', function() {
    initializeApp();
});

// Initialize the application
function initializeApp() {
    createFloatingShapes();
    setupEventListeners();
}

// Create floating shapes in the background
function createFloatingShapes() {
    const shapesContainer = document.querySelector('.floating-shapes');
    const shapeCount = 15;
    
    for (let i = 0; i < shapeCount; i++) {
        const shape = document.createElement('div');
        shape.classList.add('shape');
        
        // Random size, position, and animation
        const size = Math.random() * 100 + 50;
        shape.style.width = size + 'px';
        shape.style.height = size + 'px';
        shape.style.left = Math.random() * 100 + '%';
        shape.style.animationDelay = Math.random() * 20 + 's';
        shape.style.animationDuration = (Math.random() * 20 + 20) + 's';
        
        // Random color with green tones
        const opacity = Math.random() * 0.1 + 0.03;
        shape.style.backgroundColor = `rgba(86, 171, 47, ${opacity})`;
        
        shapesContainer.appendChild(shape);
    }
}

// Set up event listeners
function setupEventListeners() {
    // Password visibility toggle
    const togglePassword = document.getElementById('togglePassword');
    togglePassword.addEventListener('click', togglePasswordVisibility);
    
    // Form submission
    const loginForm = document.getElementById('adminLoginForm');
    loginForm.addEventListener('submit', handleLogin);
    
    // Input validation on blur
    const usernameInput = document.getElementById('username');
    const passwordInput = document.getElementById('password');
    
    usernameInput.addEventListener('blur', validateUsername);
    passwordInput.addEventListener('blur', validatePassword);
    
    // Input validation on input (real-time)
    usernameInput.addEventListener('input', clearError);
    passwordInput.addEventListener('input', clearError);
}

// Toggle password visibility
function togglePasswordVisibility() {
    const passwordInput = document.getElementById('password');
    const icon = this.querySelector('i');
    
    if (passwordInput.type === 'password') {
        passwordInput.type = 'text';
        icon.classList.remove('fa-eye');
        icon.classList.add('fa-eye-slash');
    } else {
        passwordInput.type = 'password';
        icon.classList.remove('fa-eye-slash');
        icon.classList.add('fa-eye');
    }
}

// Handle login form submission
function handleLogin(e) {
    e.preventDefault();
    
    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value.trim();
    
    // Validate form
    const isUsernameValid = validateUsername();
    const isPasswordValid = validatePassword();
    
    if (isUsernameValid && isPasswordValid) {
        // Show loading state
        setLoadingState(true);
        
        // Simulate API call (replace with actual authentication)
        setTimeout(() => {
            // Simple authentication logic
            if (username === "Admin" && password === "admin123") {
                showNotification('Login successful! Redirecting...', 'success');
                
                // Redirect after delay
                setTimeout(() => {
                    window.location.href = '../AdminDashboard/admindashboard.html';
                }, 1500);
            } else {
                setLoadingState(false);
                showNotification('Invalid credentials. Please try again.', 'error');
                document.getElementById('passwordError').textContent = 'Invalid username or password';
            }
        }, 1500);
    }
}

// Validate username field
function validateUsername() {
    const username = document.getElementById('username').value.trim();
    const errorElement = document.getElementById('usernameError');
    
    if (!username) {
        errorElement.textContent = 'Username is required';
        return false;
    }
    
    // Check if it's a valid email, phone number, or "Admin"
    if (!isValidEmail(username) && !isValidPhoneNumber(username) && username !== "Admin") {
        errorElement.textContent = 'Please enter a valid email, phone number, or Admin';
        return false;
    }
    
    errorElement.textContent = '';
    return true;
}

// Validate password field
function validatePassword() {
    const password = document.getElementById('password').value.trim();
    const errorElement = document.getElementById('passwordError');
    
    if (!password) {
        errorElement.textContent = 'Password is required';
        return false;
    }
    
    if (password.length < 6) {
        errorElement.textContent = 'Password must be at least 6 characters';
        return false;
    }
    
    errorElement.textContent = '';
    return true;
}

// Clear error message when user starts typing
function clearError() {
    const errorElement = document.getElementById(this.id + 'Error');
    if (errorElement) {
        errorElement.textContent = '';
    }
}

// Set loading state for login button
function setLoadingState(isLoading) {
    const loginButton = document.getElementById('loginButton');
    
    if (isLoading) {
        loginButton.classList.add('loading');
        loginButton.disabled = true;
    } else {
        loginButton.classList.remove('loading');
        loginButton.disabled = false;
    }
}

// Show notification
function showNotification(message, type) {
    const notification = document.getElementById('notification');
    const notificationText = notification.querySelector('.notification-text');
    const notificationIcon = notification.querySelector('i');
    
    // Set message and icon based on type
    notificationText.textContent = message;
    
    if (type === 'success') {
        notification.style.borderLeftColor = '#56ab2f';
        notificationIcon.className = 'fas fa-check-circle';
        notificationIcon.style.color = '#56ab2f';
    } else {
        notification.style.borderLeftColor = '#e74c3c';
        notificationIcon.className = 'fas fa-exclamation-circle';
        notificationIcon.style.color = '#e74c3c';
    }
    
    // Show notification
    notification.classList.add('show');
    
    // Hide after 3 seconds
    setTimeout(() => {
        notification.classList.remove('show');
    }, 3000);
}

// Helper function to validate email format
function isValidEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

// Helper function to validate phone number format
function isValidPhoneNumber(phone) {
    // Simple phone validation (10 digits, optional country code)
    const phoneRegex = /^(\+\d{1,3})?\d{10}$/;
    return phoneRegex.test(phone.replace(/\s/g, ''));
}