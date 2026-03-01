// DOM Content Loaded Event
document.addEventListener('DOMContentLoaded', function() {
    initializeDoctorLogin();
});

// Initialize the doctor login page
function initializeDoctorLogin() {
    createFloatingElements();
    setupEventListeners();
    initializeSampleDoctors();
}

// Create floating elements in the background
function createFloatingElements() {
    const container = document.getElementById('floatingElements');
    const elementCount = 12;
    
    for (let i = 0; i < elementCount; i++) {
        const element = document.createElement('div');
        element.classList.add('floating-element');
        element.innerHTML = '<i class="fas fa-plus"></i>';
        
        // Random position and animation delay
        element.style.left = Math.random() * 100 + '%';
        element.style.animationDelay = Math.random() * 15 + 's';
        element.style.fontSize = (Math.random() * 1 + 1) + 'rem';
        
        container.appendChild(element);
    }
}

// Set up event listeners
function setupEventListeners() {
    // Password visibility toggle
    const togglePassword = document.getElementById('togglePassword');
    togglePassword.addEventListener('click', togglePasswordVisibility);
    
    // Form submission
    const loginForm = document.getElementById('doctorLoginForm');
    loginForm.addEventListener('submit', handleDoctorLogin);
    
    // Input validation on blur
    const usernameInput = document.getElementById('username');
    const passwordInput = document.getElementById('password');
    
    usernameInput.addEventListener('blur', validateUsername);
    passwordInput.addEventListener('blur', validatePassword);
    
    // Input validation on input (real-time)
    usernameInput.addEventListener('input', clearError);
    passwordInput.addEventListener('input', clearError);
    
    // Remember me functionality
    const rememberMe = document.getElementById('rememberMe');
    rememberMe.addEventListener('change', handleRememberMe);
    
    // Load saved credentials if "Remember me" was checked
    loadSavedCredentials();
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

// Handle doctor login form submission
function handleDoctorLogin(e) {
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
            // Initialize doctors if not present
            initializeSampleDoctors();
            
            // Get doctors from localStorage
            const doctors = JSON.parse(localStorage.getItem('doctors') || '[]');
            console.log('Available doctors:', doctors); // Debug log
            console.log('Trying to login with:', username, password); // Debug log
            
            const found = doctors.find(doc => doc.id === username && doc.password === password);
            
            if (found) {
                // Save credentials if "Remember me" is checked
                saveCredentials(username, password);
                
                showNotification('Login successful! Redirecting...', 'success');
                
                // Redirect after delay
                setTimeout(() => {
                    window.location.href = '../DoctorDashboard/dashboard.html';
                }, 1500);
            } else {
                setLoadingState(false);
                showNotification('Invalid credentials. Please try again.', 'error');
                document.getElementById('passwordError').textContent = 'Invalid username or password';
                document.getElementById('passwordError').style.display = 'block';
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
        errorElement.style.display = 'block';
        return false;
    }
    
    // Check if it's a valid email, phone number, or "doctor"
    if (!isValidEmail(username) && !isValidPhoneNumber(username) && username !== "doctor") {
        errorElement.textContent = 'Please enter a valid email, phone number, or doctor';
        errorElement.style.display = 'block';
        return false;
    }
    
    errorElement.style.display = 'none';
    return true;
}

// Validate password field
function validatePassword() {
    const password = document.getElementById('password').value.trim();
    const errorElement = document.getElementById('passwordError');
    
    if (!password) {
        errorElement.textContent = 'Password is required';
        errorElement.style.display = 'block';
        return false;
    }
    
    if (password.length < 6) {
        errorElement.textContent = 'Password must be at least 6 characters';
        errorElement.style.display = 'block';
        return false;
    }
    
    errorElement.style.display = 'none';
    return true;
}

// Clear error message when user starts typing
function clearError() {
    const errorElement = document.getElementById(this.id + 'Error');
    if (errorElement) {
        errorElement.style.display = 'none';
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

// Handle "Remember me" functionality
function handleRememberMe() {
    const rememberMe = document.getElementById('rememberMe');
    
    if (!rememberMe.checked) {
        // Clear saved credentials if unchecked
        localStorage.removeItem('doctorCredentials');
    }
}

// Save credentials to localStorage
function saveCredentials(username, password) {
    const rememberMe = document.getElementById('rememberMe');
    
    if (rememberMe.checked) {
        const credentials = {
            username: username,
            password: password,
            timestamp: new Date().getTime()
        };
        localStorage.setItem('doctorCredentials', JSON.stringify(credentials));
    }
}

// Load saved credentials from localStorage
function loadSavedCredentials() {
    const savedCredentials = localStorage.getItem('doctorCredentials');
    
    if (savedCredentials) {
        const credentials = JSON.parse(savedCredentials);
        document.getElementById('username').value = credentials.username;
        document.getElementById('password').value = credentials.password;
        document.getElementById('rememberMe').checked = true;
        
        // Auto-validate the form
        validateUsername();
        validatePassword();
    }
}

// Initialize sample doctors for demonstration
function initializeSampleDoctors() {
    // Always reset doctors for testing
    const sampleDoctors = [
        { id: "doctor", password: "doctor123", name: "Dr. Default" },
        { id: "doctor@ayurveda.com", password: "doctor123", name: "Dr. Sharma" },
        { id: "drjain@ayurveda.com", password: "doctor123", name: "Dr. Jain" },
        { id: "1234567890", password: "doctor123", name: "Dr. Patel" }
    ];
    localStorage.setItem('doctors', JSON.stringify(sampleDoctors));
    console.log('Doctors initialized:', sampleDoctors); // Debug log
}

// Helper function to validate email format
function isValidEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

// Helper function to validate phone number format
function isValidPhoneNumber(phone) {
    // Simple phone validation (10 digits)
    const phoneRegex = /^\d{10}$/;
    return phoneRegex.test(phone.replace(/\s/g, ''));
}