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
            // Get doctors from localStorage
            const doctors = JSON.parse(localStorage.getItem('doctors') || '[]');
            console.log('Available doctors:', doctors); // Debug log
            console.log('Trying to login with:', username, password); // Debug log
            
            // More detailed debugging
            console.log('Doctor IDs available:', doctors.map(doc => doc.id));
            console.log('Doctor usernames available:', doctors.map(doc => doc.username));
            console.log('Doctor passwords available:', doctors.map(doc => doc.password));
            console.log('Doctor statuses available:', doctors.map(doc => doc.status));
            
            // If no doctors exist, initialize sample doctors
            if (doctors.length === 0) {
                console.log('No doctors found, initializing sample doctors...');
                initializeSampleDoctors();
                // Re-fetch doctors after initialization
                const newDoctors = JSON.parse(localStorage.getItem('doctors') || '[]');
                console.log('After initialization:', newDoctors);
            }
            
            // Check for both doctor ID and username login (case-insensitive)
            const found = doctors.find(doc => {
                const idMatch = doc.id && doc.id.toLowerCase() === username.toLowerCase();
                const usernameMatch = doc.username && doc.username.toLowerCase() === username.toLowerCase();
                const passwordMatch = doc.password === password;
                const isActive = doc.status === 'Active' || !doc.status; // Default to active if status not set
                
                console.log(`Checking doctor ${doc.name}:`, {
                    idMatch,
                    usernameMatch,
                    passwordMatch,
                    isActive,
                    docId: doc.id,
                    docUsername: doc.username,
                    docPassword: doc.password,
                    docStatus: doc.status
                });
                
                return (idMatch || usernameMatch) && passwordMatch && isActive;
            });
            
            console.log('Found doctor:', found);
            
            if (found) {
                // Store doctor info in localStorage for dashboard use
                localStorage.setItem('currentDoctor', JSON.stringify(found));
                localStorage.setItem('doctorName', found.name);
                
                // Save credentials if "Remember me" is checked
                saveCredentials(username, password);
                
                showNotification(`Welcome Dr. ${found.name}! Redirecting...`, 'success');
                
                // Redirect after delay
                setTimeout(() => {
                    window.location.href = '../DoctorDashboard/dashboard.html';
                }, 1500);
            } else {
                setLoadingState(false);
                
                // Check if doctor exists but is inactive
                const inactiveDoc = doctors.find(doc => 
                    (doc.id === username || doc.username === username) && 
                    doc.password === password &&
                    doc.status === 'Inactive'
                );
                
                if (inactiveDoc) {
                    showNotification('Your account has been deactivated. Please contact admin.', 'error');
                    document.getElementById('usernameError').textContent = 'Account deactivated';
                    document.getElementById('usernameError').style.display = 'block';
                } else {
                    // Show available options for debugging
                    let debugMessage = 'Invalid credentials. ';
                    if (doctors.length > 0) {
                        debugMessage += `Available IDs: ${doctors.map(d => d.id).join(', ')}`;
                    } else {
                        debugMessage += 'No doctors found in system.';
                    }
                    
                    showNotification(debugMessage, 'error');
                    document.getElementById('passwordError').textContent = 'Invalid username/ID or password';
                    document.getElementById('passwordError').style.display = 'block';
                }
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
    // Get existing doctors from localStorage
    const existingDoctors = JSON.parse(localStorage.getItem('doctors') || '[]');
    
    // Only initialize default doctors if no doctors exist
    if (existingDoctors.length === 0) {
        const sampleDoctors = [
            { 
                id: "DOC001", 
                password: "doctor123", 
                name: "Dr. Default",
                username: "doctor",
                spec: "General Ayurveda",
                contact: "1234567890",
                email: "doctor@ayursutra.clinic",
                joinDate: new Date().toISOString().split('T')[0],
                status: 'Active',
                patientsCount: 0
            }
        ];
        localStorage.setItem('doctors', JSON.stringify(sampleDoctors));
        console.log('Default doctor initialized:', sampleDoctors); // Debug log
    } else {
        console.log('Existing doctors found:', existingDoctors); // Debug log
    }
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

// Debug function to show available doctors
function debugDoctors() {
    const doctors = JSON.parse(localStorage.getItem('doctors') || '[]');
    let debugInfo = `Found ${doctors.length} doctor(s):\n\n`;
    
    if (doctors.length === 0) {
        debugInfo += 'No doctors found in localStorage.\nPlease create doctors from Admin Dashboard first.';
    } else {
        doctors.forEach((doc, index) => {
            debugInfo += `Doctor ${index + 1}:\n`;
            debugInfo += `  ID: ${doc.id}\n`;
            debugInfo += `  Username: ${doc.username || 'N/A'}\n`;
            debugInfo += `  Password: ${doc.password}\n`;
            debugInfo += `  Name: ${doc.name}\n`;
            debugInfo += `  Status: ${doc.status || 'Active'}\n`;
            debugInfo += `  Specialization: ${doc.spec || 'N/A'}\n\n`;
        });
    }
    
    alert(debugInfo);
    console.log('Debug - Available doctors:', doctors);
}