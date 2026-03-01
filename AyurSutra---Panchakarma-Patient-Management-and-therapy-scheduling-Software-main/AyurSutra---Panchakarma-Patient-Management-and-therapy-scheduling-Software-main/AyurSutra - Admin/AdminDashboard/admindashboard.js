// Global variables
let doctors = JSON.parse(localStorage.getItem('doctors') || '[]');
let doctorCounter = doctors.length > 0 ? parseInt(doctors[doctors.length-1].id.replace('DOC','')) : 100;
let patients = JSON.parse(localStorage.getItem('patients') || '[]');
let feedbacks = [
    { name: "Ravi", msg: "Very good treatment!" },
    { name: "Priya", msg: "Doctors are kind and helpful." }
];

// DOM Elements
const doctorForm = document.getElementById("doctorForm");
const doctorTableBody = document.querySelector("#doctorTable tbody");
const patientTableBody = document.querySelector("#patientTable tbody");
const patientSearchBox = document.getElementById("patientSearchBox");
const profileForm = document.getElementById("profileForm");
const adminNameEl = document.getElementById("adminName");
const adminImageEl = document.getElementById("adminImage");

// Initialize the application
document.addEventListener('DOMContentLoaded', function() {
    initializeApp();
});

function initializeApp() {
    // Initialize default patients if none exist
    if (patients.length === 0) {
        patients = [
            { id: 101, name: "Ravi Kumar", age: 35, problem: "Digestive issues", date: "2024-05-10", status: "Virechana completed. Next: Basti therapy.", contact: "9876543210" },
            { id: 102, name: "Sita Devi", age: 42, problem: "Respiratory issues", date: "2024-06-01", status: "Vamana completed. Recovery phase ongoing.", contact: "9876501234" },
            { id: 103, name: "Amit Singh", age: 29, problem: "Sinusitis", date: "2024-06-15", status: "Nasya scheduled for tomorrow.", contact: "7890654321" }
        ];
        localStorage.setItem('patients', JSON.stringify(patients));
    }
    
    // Set up event listeners
    setupEventListeners();
    
    // Render initial data
    renderDoctors();
    renderPatients();
    renderFeedback();
    initializeCharts();
    
    // Show the default section
    showSection('growthSection');
}

function setupEventListeners() {
    // Doctor form submission
    doctorForm.addEventListener("submit", handleDoctorSubmit);
    
    // Patient search
    patientSearchBox.addEventListener("input", handlePatientSearch);
    
    // Profile form submission
    profileForm.addEventListener("submit", handleProfileUpdate);
}

// Section Navigation
function showSection(sectionId) {
    // Hide all sections
    document.querySelectorAll('.container').forEach(sec => {
        sec.classList.remove('active');
    });
    
    // Show selected section
    const targetSection = document.getElementById(sectionId);
    if (targetSection) {
        targetSection.classList.add('active');
    }
    
    // Update active button in sidebar
    document.querySelectorAll('.sidebar nav button').forEach(btn => {
        btn.classList.remove('active');
    });
    
    // Find and activate the corresponding button
    const activeButton = Array.from(document.querySelectorAll('.sidebar nav button'))
        .find(btn => btn.getAttribute('onclick').includes(sectionId));
    
    if (activeButton) {
        activeButton.classList.add('active');
    }
    
    // Refresh patient table when switching to patient section
    if (sectionId === 'patientSection') {
        renderPatients();
    }
}

// Logout Function
function logout() {
    if (confirm("Are you sure you want to logout?")) {
        // In a real application, you would clear session data here
        window.location.href = '../AdminPage/login.html';
    }
}

// Doctor Management
function generatePassword(length = 8) {
    const chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$";
    return Array.from({ length }, () => chars[Math.floor(Math.random() * chars.length)]).join('');
}

function renderDoctors() {
    doctorTableBody.innerHTML = "";
    
    if (doctors.length === 0) {
        doctorTableBody.innerHTML = `
            <tr>
                <td colspan="8" style="text-align: center; padding: 20px; color: var(--text-light);">
                    No doctors added yet. Click "Add Doctor" to create the first doctor account.
                </td>
            </tr>`;
        return;
    }
    
    doctors.forEach((doc, i) => {
        const statusBadge = doc.status === 'Active' ? 
            '<span class="status-badge active">Active</span>' : 
            '<span class="status-badge inactive">Inactive</span>';
            
        doctorTableBody.innerHTML += `
            <tr>
                <td><strong>${doc.id}</strong></td>
                <td>${doc.name}</td>
                <td>${doc.spec}</td>
                <td>${doc.contact}</td>
                <td><span class="username-text">${doc.username}</span></td>
                <td><span class="password-text">${doc.password}</span></td>
                <td>${statusBadge}</td>
                <td>
                    <button onclick="viewDoctorDetails(${i})" class="action-btn view-btn" title="View Details">
                        <i class="fas fa-eye"></i>
                    </button>
                    <button onclick="toggleDoctorStatus(${i})" class="action-btn status-btn" title="Toggle Status">
                        <i class="fas fa-toggle-on"></i>
                    </button>
                    <button onclick="deleteDoctor(${i})" class="action-btn delete-btn" title="Delete Doctor">
                        <i class="fas fa-trash"></i>
                    </button>
                </td>
            </tr>`;
    });
}

function viewDoctorDetails(index) {
    const doctor = doctors[index];
    const modal = document.createElement('div');
    modal.className = 'doctor-details-modal';
    modal.innerHTML = `
        <div class="modal-content">
            <div class="modal-header">
                <h2><i class="fas fa-user-md"></i> Doctor Details</h2>
                <span class="close" onclick="this.closest('.doctor-details-modal').remove()">&times;</span>
            </div>
            <div class="modal-body">
                <div class="doctor-profile">
                    <div class="doctor-avatar">
                        <i class="fas fa-user-md"></i>
                    </div>
                    <div class="doctor-info">
                        <h3>${doctor.name}</h3>
                        <p class="specialization">${doctor.spec}</p>
                        <span class="status-badge ${doctor.status.toLowerCase()}">${doctor.status}</span>
                    </div>
                </div>
                
                <div class="details-grid">
                    <div class="detail-item">
                        <label>Doctor ID:</label>
                        <span>${doctor.id}</span>
                    </div>
                    <div class="detail-item">
                        <label>Contact:</label>
                        <span>${doctor.contact}</span>
                    </div>
                    <div class="detail-item">
                        <label>Username:</label>
                        <span>${doctor.username}</span>
                    </div>
                    <div class="detail-item">
                        <label>Email:</label>
                        <span>${doctor.email}</span>
                    </div>
                    <div class="detail-item">
                        <label>Join Date:</label>
                        <span>${new Date(doctor.joinDate).toLocaleDateString()}</span>
                    </div>
                    <div class="detail-item">
                        <label>Patients Count:</label>
                        <span>${doctor.patientsCount || 0}</span>
                    </div>
                </div>
                
                <div class="credentials-section">
                    <h4><i class="fas fa-key"></i> Login Credentials</h4>
                    <div class="credential-item">
                        <label>Password:</label>
                        <span class="password-display">${doctor.password}</span>
                        <button onclick="copyToClipboard('${doctor.password}')" class="copy-btn">
                            <i class="fas fa-copy"></i>
                        </button>
                    </div>
                </div>
            </div>
        </div>
    `;
    
    document.body.appendChild(modal);
}

function toggleDoctorStatus(index) {
    doctors[index].status = doctors[index].status === 'Active' ? 'Inactive' : 'Active';
    localStorage.setItem('doctors', JSON.stringify(doctors));
    renderDoctors();
    
    const status = doctors[index].status;
    const message = status === 'Active' ? 'activated' : 'deactivated';
    alert(`Doctor ${doctors[index].name} has been ${message}.`);
}

function handleDoctorSubmit(e) {
    e.preventDefault();
    doctorCounter++;
    
    const doctorName = document.getElementById('doctorName').value.trim();
    const doctorSpec = document.getElementById('doctorSpec').value.trim();
    const doctorContact = document.getElementById('doctorContact').value.trim();
    
    // Validate input
    if (!doctorName || !doctorSpec || !doctorContact) {
        alert('Please fill in all fields!');
        return;
    }
    
    // Check if contact already exists
    const contactExists = doctors.some(doc => doc.contact === doctorContact);
    if (contactExists) {
        alert('A doctor with this contact number already exists!');
        return;
    }
    
    const newDoctor = {
        id: "DOC" + doctorCounter.toString().padStart(3, '0'),
        name: doctorName,
        spec: doctorSpec,
        contact: doctorContact,
        password: generatePassword(),
        username: generateUsername(doctorName),
        email: generateEmail(doctorName),
        joinDate: new Date().toISOString().split('T')[0],
        status: 'Active',
        patientsCount: 0
    };
    
    doctors.push(newDoctor);
    localStorage.setItem('doctors', JSON.stringify(doctors));
    renderDoctors();
    doctorForm.reset();
    
    // Show success modal with doctor credentials
    showDoctorCredentials(newDoctor);
}

function generateUsername(name) {
    const cleanName = name.toLowerCase().replace(/\s+/g, '');
    const randomNum = Math.floor(Math.random() * 99) + 1;
    return `dr_${cleanName}${randomNum}`;
}

function generateEmail(name) {
    const cleanName = name.toLowerCase().replace(/\s+/g, '.');
    return `${cleanName}@ayursutra.clinic`;
}

function showDoctorCredentials(doctor) {
    const modal = document.createElement('div');
    modal.className = 'credentials-modal';
    modal.innerHTML = `
        <div class="modal-content">
            <div class="modal-header">
                <h2><i class="fas fa-user-md"></i> Doctor Added Successfully!</h2>
                <span class="close" onclick="this.closest('.credentials-modal').remove()">&times;</span>
            </div>
            <div class="modal-body">
                <div class="credentials-info">
                    <h3>Doctor Login Credentials</h3>
                    <div class="credential-item">
                        <label>Doctor ID:</label>
                        <span class="credential-value">${doctor.id}</span>
                        <button onclick="copyToClipboard('${doctor.id}')" class="copy-btn">
                            <i class="fas fa-copy"></i>
                        </button>
                    </div>
                    <div class="credential-item">
                        <label>Username:</label>
                        <span class="credential-value">${doctor.username}</span>
                        <button onclick="copyToClipboard('${doctor.username}')" class="copy-btn">
                            <i class="fas fa-copy"></i>
                        </button>
                    </div>
                    <div class="credential-item">
                        <label>Password:</label>
                        <span class="credential-value">${doctor.password}</span>
                        <button onclick="copyToClipboard('${doctor.password}')" class="copy-btn">
                            <i class="fas fa-copy"></i>
                        </button>
                    </div>
                    <div class="credential-item">
                        <label>Email:</label>
                        <span class="credential-value">${doctor.email}</span>
                        <button onclick="copyToClipboard('${doctor.email}')" class="copy-btn">
                            <i class="fas fa-copy"></i>
                        </button>
                    </div>
                </div>
                <div class="important-note">
                    <i class="fas fa-exclamation-triangle"></i>
                    <strong>Important:</strong> Please save these credentials securely. The doctor will need these to login to their dashboard.
                </div>
            </div>
            <div class="modal-footer">
                <button onclick="this.closest('.credentials-modal').remove()" class="btn btn-primary">
                    <i class="fas fa-check"></i> Got it!
                </button>
            </div>
        </div>
    `;
    
    document.body.appendChild(modal);
}

function copyToClipboard(text) {
    navigator.clipboard.writeText(text).then(() => {
        // Show brief confirmation
        const notification = document.createElement('div');
        notification.className = 'copy-notification';
        notification.textContent = 'Copied to clipboard!';
        document.body.appendChild(notification);
        
        setTimeout(() => {
            notification.remove();
        }, 2000);
    });
}

function deleteDoctor(index) {
    if (confirm("Are you sure you want to delete this doctor?")) {
        doctors.splice(index, 1);
        localStorage.setItem('doctors', JSON.stringify(doctors));
        renderDoctors();
    }
}

// Patient Management
function renderPatients(filter = "") {
    // Always reload patients from localStorage to reflect changes
    patients = JSON.parse(localStorage.getItem('patients') || '[]');
    patientTableBody.innerHTML = "";
    
    const filteredPatients = patients.filter(p => 
        p.name.toLowerCase().includes(filter.toLowerCase()) || 
        String(p.id).includes(filter)
    );
    
    if (filteredPatients.length === 0) {
        patientTableBody.innerHTML = `
            <tr>
                <td colspan="6" style="text-align: center; padding: 20px; color: var(--text-light);">
                    No patients found.
                </td>
            </tr>`;
        return;
    }
    
    filteredPatients.forEach(p => {
        patientTableBody.innerHTML += `
            <tr onclick="showDetails(${p.id})">
                <td>${p.id}</td>
                <td>${p.name}</td>
                <td>${p.age}</td>
                <td>${p.problem}</td>
                <td>${p.date}</td>
                <td>${p.status}</td>
            </tr>`;
    });
}

function handlePatientSearch(e) {
    renderPatients(e.target.value);
}

// Show Patient Details
function showDetails(id) {
    const patientsLatest = JSON.parse(localStorage.getItem('patients') || '[]');
    const patient = patientsLatest.find(pt => pt.id == id);
    
    if (!patient) return;
    
    document.getElementById("detailId").textContent = patient.id;
    document.getElementById("detailName").textContent = patient.name;
    document.getElementById("detailAge").textContent = patient.age;
    document.getElementById("detailProblem").textContent = patient.problem;
    document.getElementById("detailDate").textContent = patient.date;
    document.getElementById("detailStatus").textContent = patient.status;
    document.getElementById("detailContact").textContent = patient.contact;
    document.getElementById("patientDetails").style.display = "block";
}

function closeDetails() {
    document.getElementById("patientDetails").style.display = "none";
}

// Feedback Management
function renderFeedback() {
    const list = document.getElementById("feedbackList");
    const msg = document.getElementById("noFeedbackMsg");
    list.innerHTML = "";
    
    if (feedbacks.length === 0) {
        msg.style.display = "block";
    } else {
        msg.style.display = "none";
        feedbacks.forEach(f => {
            list.innerHTML += `<li><strong>${f.name}:</strong> ${f.msg}</li>`;
        });
    }
}

// Profile Update
function handleProfileUpdate(e) {
    e.preventDefault();
    
    const nameInput = document.getElementById('updateName');
    const imageInput = document.getElementById('updateImage');
    
    if (nameInput.value.trim()) {
        adminNameEl.textContent = nameInput.value.trim();
    }
    
    if (imageInput.files[0]) {
        const reader = new FileReader();
        reader.onload = e => adminImageEl.src = e.target.result;
        reader.readAsDataURL(imageInput.files[0]);
    }
    
    alert("✅ Profile updated successfully!");
    profileForm.reset();
}

// Charts Initialization
function initializeCharts() {
    const graphOptions = {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            legend: {
                labels: { font: { size: 12 } }
            }
        }
    };

    // Patient Growth Chart
    new Chart(document.getElementById('patientChart'), {
        type: 'line',
        data: {
            labels: ['Week 1', 'Week 2', 'Week 3', 'Week 4'],
            datasets: [{
                label: 'Patients',
                data: [10, 20, 30, 40],
                borderColor: '#2e7d32',
                backgroundColor: 'rgba(46, 125, 50, 0.2)',
                fill: true,
                tension: 0.4,
                pointRadius: 5,
                pointBackgroundColor: 'white'
            }]
        },
        options: { ...graphOptions }
    });

    // Revenue Growth Chart
    new Chart(document.getElementById('revenueChart'), {
        type: 'bar',
        data: {
            labels: ['Week 1', 'Week 2', 'Week 3', 'Week 4'],
            datasets: [{
                label: 'Revenue (₹)',
                data: [1000, 2000, 2500, 3000],
                backgroundColor: ['#2e7d32', '#388e3c', '#43a047', '#4caf50'],
                borderRadius: 6
            }]
        },
        options: {
            ...graphOptions,
            scales: { y: { beginAtZero: true } }
        }
    });

    // Doctor Growth Chart
    new Chart(document.getElementById('doctorChart'), {
        type: 'doughnut',
        data: {
            labels: ['Week 1', 'Week 2', 'Week 3', 'Week 4'],
            datasets: [{
                label: 'Doctors',
                data: [2, 3, 4, 5],
                backgroundColor: ['#2e7d32', '#388e3c', '#43a047', '#4caf50'],
                borderWidth: 2
            }]
        },
        options: {
            ...graphOptions,
            plugins: { legend: { position: 'bottom' } }
        }
    });
}