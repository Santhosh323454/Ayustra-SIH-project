// Demo patient data with treatment history
let patientData = [
    { 
        id: '101', 
        name: 'Ravi Kumar', 
        age: 35, 
        gender: 'Male',
        phone: '9876543210',
        email: 'ravi.kumar@email.com',
        problem: 'Digestive issues', 
        condition: 'Chronic digestive issues, bloating, and constipation',
        symptoms: 'Bloating after meals, irregular bowel movements, fatigue',
        allergies: 'None known',
        medicalHistory: 'No major medical history. Family history of diabetes.',
        startDate: '2024-05-10', 
        lastVisit: '2024-12-10',
        status: 'Virechana completed. Next: Basti therapy.', 
        password: 'pass101',
        treatmentHistory: [
            {
                id: 'tr001',
                type: 'Virechana',
                date: '2024-12-10',
                doctor: 'Dr. Ayurveda',
                duration: '45 minutes',
                description: 'Completed Virechana therapy for digestive cleansing. Patient responded well to the treatment.',
                medicines: 'Triphala powder - 1 tsp twice daily, Abhayarishta - 20ml after meals',
                notes: 'Continue dietary restrictions for 3 more days. Schedule Basti therapy next week.',
                addedOn: '2024-12-10T10:00:00Z'
            },
            {
                id: 'tr002',
                type: 'Consultation',
                date: '2024-11-25',
                doctor: 'Dr. Ayurveda',
                duration: '30 minutes',
                description: 'Initial consultation and assessment. Determined Pitta dosha imbalance causing digestive issues.',
                medicines: 'Pachak churna - before meals, Digestive tea blend',
                notes: 'Recommended dietary changes. Avoid spicy and oily foods. Prepare for Panchakarma treatment.',
                addedOn: '2024-11-25T14:30:00Z'
            }
        ]
    },
    { 
        id: '102', 
        name: 'Sita Devi', 
        age: 42, 
        gender: 'Female',
        phone: '9876543211',
        email: 'sita.devi@email.com',
        problem: 'Respiratory issues', 
        condition: 'Chronic asthma and seasonal allergies',
        symptoms: 'Breathing difficulties, wheezing, nasal congestion',
        allergies: 'Dust mites, pollen',
        medicalHistory: 'Asthma since childhood, currently on inhalers',
        startDate: '2024-06-01', 
        lastVisit: '2024-12-05',
        status: 'Vamana completed. Recovery phase ongoing.', 
        password: 'pass102',
        treatmentHistory: [
            {
                id: 'tr003',
                type: 'Follow-up',
                date: '2024-12-05',
                doctor: 'Dr. Ayurveda',
                duration: '25 minutes',
                description: 'Follow-up after Vamana therapy. Significant improvement in breathing and reduced wheezing.',
                medicines: 'Sitopaladi churna - 1/2 tsp with honey twice daily, Vasavleha - 1 tsp morning',
                notes: 'Continue respiratory exercises. Avoid cold foods. Next consultation in 2 weeks.',
                addedOn: '2024-12-05T11:15:00Z'
            },
            {
                id: 'tr004',
                type: 'Vamana',
                date: '2024-11-20',
                doctor: 'Dr. Ayurveda',
                duration: '90 minutes',
                description: 'Therapeutic vomiting procedure to eliminate excess Kapha dosha from respiratory system.',
                medicines: 'Pre-treatment: Ghee preparation, Post-treatment: light diet',
                notes: 'Procedure completed successfully. Patient felt immediate relief in breathing.',
                addedOn: '2024-11-20T09:00:00Z'
            }
        ]
    },
    { 
        id: '103', 
        name: 'Amit Singh', 
        age: 29, 
        gender: 'Male',
        phone: '9876543212',
        email: 'amit.singh@email.com',
        problem: 'Sinusitis', 
        condition: 'Chronic sinusitis with headaches',
        symptoms: 'Blocked nose, facial pain, headaches, thick nasal discharge',
        allergies: 'Seasonal allergies to grass pollen',
        medicalHistory: 'Recurrent sinusitis episodes for 3 years',
        startDate: '2024-06-15', 
        lastVisit: '2024-12-08',
        status: 'Nasya therapy in progress.', 
        password: 'pass103',
        treatmentHistory: [
            {
                id: 'tr005',
                type: 'Nasya',
                date: '2024-12-08',
                doctor: 'Dr. Ayurveda',
                duration: '30 minutes',
                description: 'Nasal administration of medicated oils for sinus drainage and relief.',
                medicines: 'Anu taila for nasya, Trikatu churna with warm water',
                notes: 'Patient reported immediate relief in nasal congestion. Continue for 5 more days.',
                addedOn: '2024-12-08T16:00:00Z'
            },
            {
                id: 'tr006',
                type: 'Consultation',
                date: '2024-11-28',
                doctor: 'Dr. Ayurveda',
                duration: '35 minutes',
                description: 'Assessment revealed excess Kapha dosha in head region causing chronic sinusitis.',
                medicines: 'Steam inhalation with eucalyptus, Talisadi churna',
                notes: 'Recommended lifestyle changes and preparation for Nasya therapy.',
                addedOn: '2024-11-28T10:45:00Z'
            }
        ]
    }
];

// Initialize dashboard
document.addEventListener('DOMContentLoaded', function() {
    // Initialize demo data in localStorage if not exists
    if (!localStorage.getItem('patients') || localStorage.getItem('patients') === '[]') {
        localStorage.setItem('patients', JSON.stringify(patientData));
    }
    
    // Load saved doctor name if exists
    const savedName = localStorage.getItem('doctorName');
    if (savedName) {
        document.getElementById('doctor-name').textContent = savedName;
    }
    
    // Set up event listeners
    setupEventListeners();
    
    // Show patient progress by default
    showPatientProgress();
});

function setupEventListeners() {
    // Navigation links
    document.getElementById('patient-progress-link').addEventListener('click', showPatientProgress);
    document.getElementById('appointments-link').addEventListener('click', showAppointments);
    document.getElementById('add-patient-link').addEventListener('click', showAddPatientForm);
    document.getElementById('feedback-link').addEventListener('click', showFeedback);
    document.getElementById('update-profile-link').addEventListener('click', showUpdateProfile);
    document.getElementById('ai-link').addEventListener('click', showAIAssistant);
    document.getElementById('logout-btn').addEventListener('click', logout);
}

function setActiveNav(activeId) {
    // Remove active class from all nav items
    document.querySelectorAll('.sidebar-menu a').forEach(link => {
        link.classList.remove('active');
    });
    
    // Add active class to clicked item
    if (activeId) {
        document.getElementById(activeId).classList.add('active');
    }
}

function generatePatientId() {
    let maxId = patientData.reduce((max, p) => Math.max(max, parseInt(p.id)), 100);
    return (maxId + 1).toString();
}

function generatePassword(length = 8) {
    const chars = 'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';
    let password = '';
    for (let i = 0; i < length; i++) {
        password += chars.charAt(Math.floor(Math.random() * chars.length));
    }
    return password;
}

function renderPatientTable(patients) {
    if (patients.length === 0) {
        return '<tr><td colspan="6" style="text-align:center;padding:30px;color:var(--text-light);">No patients found.</td></tr>';
    }
    
    return patients.map(p => `
        <tr onclick="showPatientDetails('${p.id}')">
            <td>${p.id}</td>
            <td>${p.name}</td>
            <td>${p.age}</td>
            <td>${p.problem}</td>
            <td>${p.phone || ''}</td>
            <td>${p.password || ''}</td>
        </tr>
    `).join('');
}

function showPatientDetails(patientId) {
    // First try localStorage, then fallback to patientData
    const patients = JSON.parse(localStorage.getItem('patients') || '[]');
    let patient = patients.find(p => p.id === patientId);
    
    if (!patient) {
        patient = patientData.find(p => p.id === patientId);
        if (patient) {
            // Sync to localStorage if found in patientData but not in localStorage
            patients.push(patient);
            localStorage.setItem('patients', JSON.stringify(patients));
        }
    }
    
    if (!patient) {
        alert('Patient not found!');
        return;
    }
    
    const main = document.getElementById('main-content');
    main.innerHTML = `
        <div class="section-container">
            <div class="patient-header">
                <button onclick="showPatientProgress()" class="back-btn">
                    <i class="fas fa-arrow-left"></i> Back to Patient Progress
                </button>
                <button onclick="editPatient('${patient.id}')" class="edit-patient-btn">
                    <i class="fas fa-edit"></i> Edit Patient
                </button>
            </div>
            <h2 class="section-title">Patient Details - ${patient.name}</h2>
            <div class="patient-content">
                <div class="patient-details-card">
                    <div class="detail-section">
                        <h3>Basic Information</h3>
                        <div class="detail-item">
                            <span class="detail-label">Patient ID:</span>
                            <span class="detail-value">${patient.id}</span>
                        </div>
                        <div class="detail-item">
                            <span class="detail-label">Name:</span>
                            <span class="detail-value">${patient.name}</span>
                        </div>
                        <div class="detail-item">
                            <span class="detail-label">Age:</span>
                            <span class="detail-value">${patient.age}</span>
                        </div>
                        <div class="detail-item">
                            <span class="detail-label">Phone:</span>
                            <span class="detail-value">${patient.phone}</span>
                        </div>
                        <div class="detail-item">
                            <span class="detail-label">Problem:</span>
                            <span class="detail-value">${patient.problem}</span>
                        </div>
                    </div>
                    
                    <div class="detail-section">
                        <h3>Treatment Progress</h3>
                        <div class="detail-item">
                            <span class="detail-label">Start Date:</span>
                            <span class="detail-value">${patient.startDate || 'Not started'}</span>
                        </div>
                        <div class="detail-item">
                            <span class="detail-label">Current Status:</span>
                        <span class="detail-value">${patient.status || 'Initial consultation pending'}</span>
                    </div>
                </div>
                
                <div class="detail-section">
                    <h3>Treatment Plan</h3>
                    <p>Customized Panchakarma therapy based on patient's constitution and condition.</p>
                </div>
                
                <div class="detail-section">
                    <h3>Treatment History</h3>
                    <div id="treatment-history">
                        ${generateTreatmentHistory(patient)}
                    </div>
                    <button class="add-treatment-btn" onclick="addNewTreatment('${patient.id}')">
                        <i class="fas fa-plus"></i> Add New Treatment
                    </button>
                </div>
            </div>
        </div>
    `;
}

function showPatientProgress() {
    setActiveNav('patient-progress-link');
    
    const main = document.getElementById('main-content');
    main.innerHTML = `
        <div class="section-container">
            <h2 class="section-title">Patient Progress</h2>
            <div class="search-bar-wrapper">
                <input type="text" id="search-bar" class="search-bar-input" placeholder="Search by Patient Name or ID">
                <i class="fas fa-search search-bar-icon"></i>
            </div>
            <div class="table-container">
                <table class="section-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Name</th>
                            <th>Age</th>
                            <th>Problem</th>
                            <th>Phone</th>
                            <th>Password</th>
                        </tr>
                    </thead>
                    <tbody id="patient-table-body">
                        ${renderPatientTable(patientData)}
                    </tbody>
                </table>
            </div>
        </div>
    `;
    
    const searchBar = document.getElementById('search-bar');
    searchBar.addEventListener('input', function() {
        const query = searchBar.value.trim().toLowerCase();
        const filtered = patientData.filter(p =>
            p.name.toLowerCase().includes(query) || p.id.includes(query)
        );
        document.getElementById('patient-table-body').innerHTML = renderPatientTable(filtered);
    });
    
    // Focus on search bar
    searchBar.focus();
}

function showAddPatientForm() {
    setActiveNav('add-patient-link');
    
    const main = document.getElementById('main-content');
    main.innerHTML = `
        <div class="section-container">
            <h2 class="section-title">Add New Patient</h2>
            <div class="form-container">
                <form id="patientForm">
                    <div class="form-group">
                        <label for="patientName">Full Name</label>
                        <input type="text" id="patientName" required placeholder="Enter patient's full name">
                    </div>
                    <div class="form-group">
                        <label for="patientAge">Age</label>
                        <input type="number" id="patientAge" required placeholder="Enter patient's age" min="1" max="120">
                    </div>
                    <div class="form-group">
                        <label for="patientProblem">Health Problem</label>
                        <input type="text" id="patientProblem" required placeholder="Describe the health issue">
                    </div>
                    <div class="form-group">
                        <label for="patientContact">Contact Number</label>
                        <input type="text" id="patientContact" required placeholder="Enter phone number">
                    </div>
                    <div class="form-group">
                        <label for="patientDate">Start Date</label>
                        <input type="date" id="patientDate" required>
                    </div>
                    <div class="form-group">
                        <label for="patientStatus">Initial Status</label>
                        <input type="text" id="patientStatus" required placeholder="Enter initial treatment status">
                    </div>
                    <button type="submit" class="submit-btn">
                        <i class="fas fa-user-plus"></i> Add Patient
                    </button>
                </form>
                <div id="new-patient-info" class="text-center mt-20" style="color:var(--primary);font-weight:500;"></div>
            </div>
        </div>
    `;
    
    const form = document.getElementById('patientForm');
    form.addEventListener('submit', function(e) {
        e.preventDefault();
        const id = generatePatientId();
        const password = generatePassword();
        const name = document.getElementById('patientName').value.trim();
        const age = document.getElementById('patientAge').value.trim();
        const problem = document.getElementById('patientProblem').value.trim();
        const phone = document.getElementById('patientContact').value.trim();
        const startDate = document.getElementById('patientDate').value.trim();
        const status = document.getElementById('patientStatus').value.trim();
        
        if(name && age && problem && phone && startDate && status) {
            patientData.push({id, name, age, problem, phone, startDate, status, password});
            document.getElementById('new-patient-info').innerHTML = `
                <i class="fas fa-check-circle"></i> Patient added successfully!<br>
                <strong>ID: ${id}</strong><br>
                <strong>Password: ${password}</strong>
            `;
            form.reset();
        }
    });
    
    // Set default date to today
    document.getElementById('patientDate').valueAsDate = new Date();
}

function showFeedback() {
    setActiveNav('feedback-link');
    
    const main = document.getElementById('main-content');
    const feedbackData = [
        { id: '101', name: 'Ravi Kumar', feedback: 'Excellent care and attention during treatment. The Panchakarma therapy has significantly improved my digestive issues.' },
        { id: '102', name: 'Sita Devi', feedback: 'Very satisfied with the results and staff. The respiratory therapy has helped me breathe better than I have in years.' },
        { id: '103', name: 'Amit Singh', feedback: 'Therapy was effective, thank you! My sinusitis has improved dramatically after the Nasya treatment.' }
    ];
    
    main.innerHTML = `
        <div class="section-container">
            <h2 class="section-title">Patient Feedback</h2>
            <div class="feedback-list">
                ${feedbackData.map(f => `
                    <div class="feedback-item">
                        <div class="feedback-patient">
                            <i class="fas fa-user-injured"></i>
                            ${f.name} (ID: ${f.id})
                        </div>
                        <div class="feedback-content">
                            "${f.feedback}"
                        </div>
                    </div>
                `).join('')}
            </div>
        </div>
    `;
}

function showUpdateProfile() {
    setActiveNav('update-profile-link');
    
    const main = document.getElementById('main-content');
    main.innerHTML = `
        <div class="section-container">
            <h2 class="section-title">Update Profile</h2>
            <div class="form-container">
                <form id="profileForm">
                    <div class="form-group">
                        <label for="updateName">Doctor Name</label>
                        <input type="text" id="updateName" placeholder="Enter your full name">
                    </div>
                    <div class="form-group">
                        <label for="updateSpecialization">Specialization</label>
                        <input type="text" id="updateSpecialization" placeholder="Enter your specialization">
                    </div>
                    <div class="form-group">
                        <label for="updateImage">Profile Image</label>
                        <input type="file" id="updateImage" accept="image/*">
                    </div>
                    <button type="submit" class="submit-btn">
                        <i class="fas fa-save"></i> Update Profile
                    </button>
                </form>
                <div id="profile-update-msg" class="text-center mt-20"></div>
            </div>
        </div>
    `;
    
    document.getElementById('profileForm').addEventListener('submit', function(e) {
        e.preventDefault();
        const newName = document.getElementById('updateName').value.trim();
        if(newName) {
            document.getElementById('doctor-name').textContent = newName;
            localStorage.setItem('doctorName', newName);
        }
        
        const fileInput = document.getElementById('updateImage');
        if(fileInput.files && fileInput.files[0]) {
            const reader = new FileReader();
            reader.onload = function(e) {
                document.querySelector('.profile-img').innerHTML = `<img src='${e.target.result}' alt='Doctor' style='width:100%;height:100%;border-radius:50%;object-fit:cover;'>`;
            };
            reader.readAsDataURL(fileInput.files[0]);
        }
        
        document.getElementById('profile-update-msg').innerHTML = `
            <i class="fas fa-check-circle" style="color:var(--primary);"></i> Profile updated successfully!
        `;
    });
}

function showAIAssistant() {
    setActiveNav('ai-link');
    
    const main = document.getElementById('main-content');
    main.innerHTML = `
        <div class="section-container">
            <h2 class="section-title">AI Assistant</h2>
            <div class="ai-placeholder">
                <i class="fas fa-robot"></i>
                <h3>AI Features Coming Soon</h3>
                <p>We're working on integrating AI-powered tools to help you with:</p>
                <ul style="text-align:left;display:inline-block;margin-top:15px;">
                    <li>Personalized therapy recommendations</li>
                    <li>Patient progress predictions</li>
                    <li>Treatment outcome analysis</li>
                    <li>Dosha imbalance detection</li>
                </ul>
            </div>
        </div>
    `;
}

function showAppointments() {
    setActiveNav('appointments-link');
    
    // Get appointments from localStorage
    const appointments = JSON.parse(localStorage.getItem('appointments') || '[]');
    const currentDoctorName = document.getElementById('doctor-name').textContent;
    
    // Filter appointments for current doctor or those without specific doctor preference
    const doctorAppointments = appointments.filter(apt => 
        apt.doctorPreference === currentDoctorName || 
        apt.doctorPreference === 'Any available doctor' || 
        apt.doctorPreference === ''
    );
    
    const main = document.getElementById('main-content');
    main.innerHTML = `
        <div class="section-container">
            <h2 class="section-title">
                <i class="fas fa-calendar-check"></i> Appointments Management
            </h2>
            <div class="appointments-stats">
                <div class="stat-card">
                    <div class="stat-icon"><i class="fas fa-clock"></i></div>
                    <div class="stat-info">
                        <span class="stat-number">${doctorAppointments.filter(apt => apt.status === 'Pending').length}</span>
                        <span class="stat-label">Pending</span>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon"><i class="fas fa-check-circle"></i></div>
                    <div class="stat-info">
                        <span class="stat-number">${doctorAppointments.filter(apt => apt.status === 'Confirmed').length}</span>
                        <span class="stat-label">Confirmed</span>
                    </div>
                </div>
                <div class="stat-card">
                    <div class="stat-icon"><i class="fas fa-calendar-day"></i></div>
                    <div class="stat-info">
                        <span class="stat-number">${doctorAppointments.length}</span>
                        <span class="stat-label">Total</span>
                    </div>
                </div>
            </div>
            <div class="appointments-header">
                <div class="search-bar-wrapper">
                    <input type="text" id="appointment-search" class="search-bar-input" placeholder="Search by Patient Name or Appointment ID">
                    <i class="fas fa-search search-bar-icon"></i>
                </div>
                <button class="btn-add-appointment" onclick="showBookAppointmentForm()">
                    <i class="fas fa-calendar-plus"></i> Book New Appointment
                </button>
            </div>
            <div class="table-container">
                <table class="section-table">
                    <thead>
                        <tr>
                            <th>Apt ID</th>
                            <th>Patient Name</th>
                            <th>Age</th>
                            <th>Phone</th>
                            <th>Date</th>
                            <th>Time</th>
                            <th>Problem</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody id="appointments-table-body">
                        ${generateAppointmentsTable(doctorAppointments)}
                    </tbody>
                </table>
            </div>
            ${doctorAppointments.length === 0 ? '<div class="no-data"><i class="fas fa-calendar-times"></i><p>No appointments found</p></div>' : ''}
        </div>
    `;
    
    // Add search functionality
    document.getElementById('appointment-search').addEventListener('input', function() {
        const searchTerm = this.value.toLowerCase();
        const filteredAppointments = doctorAppointments.filter(apt => 
            apt.patientName.toLowerCase().includes(searchTerm) || 
            apt.id.toLowerCase().includes(searchTerm)
        );
        document.getElementById('appointments-table-body').innerHTML = generateAppointmentsTable(filteredAppointments);
    });
}

function generateAppointmentsTable(appointments) {
    return appointments.map(apt => `
        <tr>
            <td>${apt.id}</td>
            <td>${apt.patientName}</td>
            <td>${apt.patientAge}</td>
            <td>${apt.patientPhone}</td>
            <td>${formatDate(apt.preferredDate)}</td>
            <td>${formatTime(apt.preferredTime)}</td>
            <td class="problem-cell" title="${apt.healthProblem}">${apt.healthProblem.length > 30 ? apt.healthProblem.substring(0, 30) + '...' : apt.healthProblem}</td>
            <td>
                <span class="status-badge ${apt.status.toLowerCase()}">${apt.status}</span>
            </td>
            <td class="action-buttons">
                ${apt.status === 'Pending' ? `
                    <button class="btn btn-confirm" onclick="updateAppointmentStatus('${apt.id}', 'Confirmed')" title="Confirm Appointment">
                        <i class="fas fa-check"></i>
                    </button>
                    <button class="btn btn-reject" onclick="updateAppointmentStatus('${apt.id}', 'Cancelled')" title="Cancel Appointment">
                        <i class="fas fa-times"></i>
                    </button>
                ` : ''}
                ${apt.status === 'Confirmed' ? `
                    <button class="btn btn-complete" onclick="updateAppointmentStatus('${apt.id}', 'Completed')" title="Mark as Completed">
                        <i class="fas fa-check-double"></i>
                    </button>
                    <button class="btn btn-reject" onclick="updateAppointmentStatus('${apt.id}', 'Cancelled')" title="Cancel Appointment">
                        <i class="fas fa-times"></i>
                    </button>
                ` : ''}
                ${apt.status === 'Completed' || apt.status === 'Cancelled' ? `
                    <button class="btn btn-delete" onclick="deleteAppointment('${apt.id}')" title="Delete Appointment">
                        <i class="fas fa-trash"></i>
                    </button>
                ` : ''}
                <button class="btn btn-view" onclick="viewAppointmentDetails('${apt.id}')" title="View Details">
                    <i class="fas fa-eye"></i>
                </button>
            </td>
        </tr>
    `).join('');
}

function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', { 
        year: 'numeric', 
        month: 'short', 
        day: 'numeric' 
    });
}

function formatTime(timeString) {
    const [hours, minutes] = timeString.split(':');
    const hour = parseInt(hours);
    const ampm = hour >= 12 ? 'PM' : 'AM';
    const hour12 = hour % 12 || 12;
    return `${hour12}:${minutes} ${ampm}`;
}

function updateAppointmentStatus(appointmentId, newStatus) {
    const appointments = JSON.parse(localStorage.getItem('appointments') || '[]');
    const appointmentIndex = appointments.findIndex(apt => apt.id === appointmentId);
    
    if (appointmentIndex !== -1) {
        appointments[appointmentIndex].status = newStatus;
        localStorage.setItem('appointments', JSON.stringify(appointments));
        
        // Show success message
        showNotification(`Appointment ${newStatus.toLowerCase()} successfully!`, 'success');
        
        // Refresh the appointments view
        showAppointments();
    }
}

function deleteAppointment(appointmentId) {
    if (confirm('Are you sure you want to delete this appointment? This action cannot be undone.')) {
        const appointments = JSON.parse(localStorage.getItem('appointments') || '[]');
        const filteredAppointments = appointments.filter(apt => apt.id !== appointmentId);
        
        localStorage.setItem('appointments', JSON.stringify(filteredAppointments));
        
        // Show success message
        showNotification('Appointment deleted successfully!', 'success');
        
        // Refresh the appointments view
        showAppointments();
    }
}

function getAvailableTimeSlots(selectedDate) {
    const appointments = JSON.parse(localStorage.getItem('appointments') || '[]');
    const allTimeSlots = ['09:00', '10:00', '11:00', '12:00', '14:00', '15:00', '16:00', '17:00'];
    
    // Get booked time slots for the selected date (only confirmed appointments)
    const bookedSlots = appointments
        .filter(apt => apt.preferredDate === selectedDate && apt.status === 'Confirmed')
        .map(apt => apt.preferredTime);
    
    // Return available slots
    return allTimeSlots.filter(slot => !bookedSlots.includes(slot));
}

function viewAppointmentDetails(appointmentId) {
    const appointments = JSON.parse(localStorage.getItem('appointments') || '[]');
    const appointment = appointments.find(apt => apt.id === appointmentId);
    
    if (appointment) {
        const modal = document.createElement('div');
        modal.className = 'appointment-modal';
        modal.innerHTML = `
            <div class="modal-content">
                <div class="modal-header">
                    <h3><i class="fas fa-calendar-check"></i> Appointment Details</h3>
                    <button class="close-btn" onclick="this.parentElement.parentElement.parentElement.remove()">
                        <i class="fas fa-times"></i>
                    </button>
                </div>
                <div class="modal-body">
                    <div class="appointment-detail-grid">
                        <div class="detail-item">
                            <label>Appointment ID:</label>
                            <span>${appointment.id}</span>
                        </div>
                        <div class="detail-item">
                            <label>Patient Name:</label>
                            <span>${appointment.patientName}</span>
                        </div>
                        <div class="detail-item">
                            <label>Age:</label>
                            <span>${appointment.patientAge} years</span>
                        </div>
                        <div class="detail-item">
                            <label>Phone:</label>
                            <span>${appointment.patientPhone}</span>
                        </div>
                        <div class="detail-item">
                            <label>Email:</label>
                            <span>${appointment.patientEmail || 'Not provided'}</span>
                        </div>
                        <div class="detail-item">
                            <label>Appointment Date:</label>
                            <span>${formatDate(appointment.preferredDate)}</span>
                        </div>
                        <div class="detail-item">
                            <label>Appointment Time:</label>
                            <span>${formatTime(appointment.preferredTime)}</span>
                        </div>
                        <div class="detail-item">
                            <label>Status:</label>
                            <span class="status-badge ${appointment.status.toLowerCase()}">${appointment.status}</span>
                        </div>
                        <div class="detail-item full-width">
                            <label>Health Problem/Concern:</label>
                            <p class="health-problem">${appointment.healthProblem}</p>
                        </div>
                        <div class="detail-item">
                            <label>Doctor Preference:</label>
                            <span>${appointment.doctorPreference}</span>
                        </div>
                        <div class="detail-item">
                            <label>Booking Date:</label>
                            <span>${formatDate(appointment.bookingDate)}</span>
                        </div>
                    </div>
                </div>
            </div>
        `;
        document.body.appendChild(modal);
        
        // Close modal on outside click
        modal.addEventListener('click', function(e) {
            if (e.target === modal) {
                modal.remove();
            }
        });
    }
}

function showNotification(message, type = 'info') {
    const notification = document.createElement('div');
    notification.className = `notification ${type}`;
    notification.innerHTML = `
        <div class="notification-content">
            <i class="fas ${type === 'success' ? 'fa-check-circle' : 'fa-info-circle'}"></i>
            <span>${message}</span>
        </div>
    `;
    
    document.body.appendChild(notification);
    
    // Auto remove after 3 seconds
    setTimeout(() => {
        notification.remove();
    }, 3000);
}

function showBookAppointmentForm() {
    const currentDoctorName = document.getElementById('doctor-name').textContent;
    
    const modal = document.createElement('div');
    modal.className = 'appointment-modal';
    modal.innerHTML = `
        <div class="modal-content">
            <div class="modal-header">
                <h3><i class="fas fa-calendar-plus"></i> Book New Appointment</h3>
                <button class="close-btn" onclick="this.parentElement.parentElement.parentElement.remove()">
                    <i class="fas fa-times"></i>
                </button>
            </div>
            <div class="modal-body">
                <form id="doctorAppointmentForm" class="doctor-appointment-form">
                    <div class="form-row">
                        <div class="form-group">
                            <label for="doctorPatientName"><i class="fas fa-user"></i> Patient Name</label>
                            <input type="text" id="doctorPatientName" name="patientName" required placeholder="Enter patient's full name">
                        </div>
                        <div class="form-group">
                            <label for="doctorPatientAge"><i class="fas fa-birthday-cake"></i> Age</label>
                            <input type="number" id="doctorPatientAge" name="patientAge" required placeholder="Age" min="1" max="120">
                        </div>
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label for="doctorPatientPhone"><i class="fas fa-phone"></i> Phone Number</label>
                            <input type="tel" id="doctorPatientPhone" name="patientPhone" required placeholder="Contact number">
                        </div>
                        <div class="form-group">
                            <label for="doctorPatientEmail"><i class="fas fa-envelope"></i> Email</label>
                            <input type="email" id="doctorPatientEmail" name="patientEmail" placeholder="Email (optional)">
                        </div>
                    </div>

                    <div class="form-group">
                        <label for="doctorHealthProblem"><i class="fas fa-notes-medical"></i> Health Problem/Concern</label>
                        <textarea id="doctorHealthProblem" name="healthProblem" required placeholder="Describe the health concern or symptoms" rows="3"></textarea>
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label for="doctorPreferredDate"><i class="fas fa-calendar"></i> Appointment Date</label>
                            <input type="date" id="doctorPreferredDate" name="preferredDate" required min="">
                        </div>
                        <div class="form-group">
                            <label for="doctorPreferredTime"><i class="fas fa-clock"></i> Appointment Time</label>
                            <select id="doctorPreferredTime" name="preferredTime" required>
                                <option value="">Select date first to see available times</option>
                            </select>
                            <small class="time-slot-info" style="color: #666; font-size: 0.9rem; margin-top: 0.3rem;">
                                Available time slots will appear after selecting a date
                            </small>
                        </div>
                    </div>

                    <div class="form-group">
                        <label for="doctorAppointmentStatus"><i class="fas fa-info-circle"></i> Appointment Status</label>
                        <select id="doctorAppointmentStatus" name="status" required>
                            <option value="Confirmed">Confirmed</option>
                            <option value="Pending">Pending</option>
                        </select>
                    </div>

                    <div class="form-actions">
                        <button type="button" onclick="this.closest('.appointment-modal').remove()" class="btn-cancel">
                            <i class="fas fa-times"></i> Cancel
                        </button>
                        <button type="submit" class="btn-book">
                            <i class="fas fa-calendar-check"></i> Book Appointment
                        </button>
                    </div>
                </form>
            </div>
        </div>
    `;
    
    document.body.appendChild(modal);
    
    // Set minimum date to today
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('doctorPreferredDate').min = today;
    
    // Add date change event listener to update available time slots
    document.getElementById('doctorPreferredDate').addEventListener('change', function() {
        const selectedDate = this.value;
        const timeSelect = document.getElementById('doctorPreferredTime');
        const timeInfo = document.querySelector('.time-slot-info');
        
        if (selectedDate) {
            const availableSlots = getAvailableTimeSlots(selectedDate);
            
            // Clear existing options
            timeSelect.innerHTML = '<option value="">Select available time slot</option>';
            
            if (availableSlots.length > 0) {
                // Add available time slots
                availableSlots.forEach(slot => {
                    const [hours, minutes] = slot.split(':');
                    const hour = parseInt(hours);
                    const ampm = hour >= 12 ? 'PM' : 'AM';
                    const hour12 = hour % 12 || 12;
                    const timeLabel = `${hour12}:${minutes} ${ampm}`;
                    
                    const option = document.createElement('option');
                    option.value = slot;
                    option.textContent = timeLabel;
                    timeSelect.appendChild(option);
                });
                
                timeInfo.textContent = `${availableSlots.length} time slots available`;
                timeInfo.style.color = '#28a745';
            } else {
                timeInfo.textContent = 'No available time slots for this date';
                timeInfo.style.color = '#dc3545';
            }
        } else {
            timeSelect.innerHTML = '<option value="">Select date first to see available times</option>';
            timeInfo.textContent = 'Available time slots will appear after selecting a date';
            timeInfo.style.color = '#666';
        }
    });
    
    // Handle form submission
    document.getElementById('doctorAppointmentForm').addEventListener('submit', function(e) {
        e.preventDefault();
        
        // Get form data
        const formData = {
            id: generateAppointmentId(),
            patientName: document.getElementById('doctorPatientName').value,
            patientAge: document.getElementById('doctorPatientAge').value,
            patientPhone: document.getElementById('doctorPatientPhone').value,
            patientEmail: document.getElementById('doctorPatientEmail').value,
            healthProblem: document.getElementById('doctorHealthProblem').value,
            preferredDate: document.getElementById('doctorPreferredDate').value,
            preferredTime: document.getElementById('doctorPreferredTime').value,
            doctorPreference: currentDoctorName,
            status: document.getElementById('doctorAppointmentStatus').value,
            bookingDate: new Date().toISOString().split('T')[0],
            bookingTime: new Date().toLocaleTimeString(),
            bookedBy: 'Doctor'
        };

        // Save to localStorage
        let appointments = JSON.parse(localStorage.getItem('appointments') || '[]');
        appointments.push(formData);
        localStorage.setItem('appointments', JSON.stringify(appointments));

        // Show success message
        showNotification('Appointment booked successfully!', 'success');
        
        // Close modal
        modal.remove();
        
        // Refresh appointments view
        showAppointments();
    });
    
    // Close modal on outside click
    modal.addEventListener('click', function(e) {
        if (e.target === modal) {
            modal.remove();
        }
    });
}

// Generate treatment history HTML
function generateTreatmentHistory(patient) {
    const treatments = patient.treatmentHistory || [];
    
    if (treatments.length === 0) {
        return '<p class="no-history">No previous treatments recorded</p>';
    }
    
    return treatments.map(treatment => `
        <div class="treatment-entry">
            <div class="treatment-date">
                <strong>${new Date(treatment.date).toLocaleDateString()}</strong>
            </div>
            <div class="treatment-details">
                <h4>${treatment.type}</h4>
                <p><strong>Doctor:</strong> ${treatment.doctor}</p>
                <p><strong>Description:</strong> ${treatment.description}</p>
                <p><strong>Duration:</strong> ${treatment.duration}</p>
                ${treatment.medicines ? `<p><strong>Medicines:</strong> ${treatment.medicines}</p>` : ''}
                ${treatment.notes ? `<p><strong>Notes:</strong> ${treatment.notes}</p>` : ''}
            </div>
        </div>
    `).join('');
}

// Edit patient function
function editPatient(patientId) {
    const patients = JSON.parse(localStorage.getItem('patients') || '[]');
    let patient = patients.find(p => p.id === patientId);
    
    // If not found in localStorage, try patientData array
    if (!patient) {
        patient = patientData.find(p => p.id === patientId);
        if (patient) {
            // Add to localStorage if found in patientData
            patients.push(patient);
            localStorage.setItem('patients', JSON.stringify(patients));
        }
    }
    
    if (!patient) {
        alert('Patient not found!');
        return;
    }
    
    const modal = document.createElement('div');
    modal.className = 'modal';
    modal.innerHTML = `
        <div class="modal-content">
            <div class="modal-header">
                <h2>Edit Patient Details</h2>
                <span class="close" onclick="this.closest('.modal').remove()">&times;</span>
            </div>
            <form id="edit-patient-form" class="patient-form">
                <div class="form-group">
                    <label for="edit-name">Full Name:</label>
                    <input type="text" id="edit-name" value="${patient.name}" required>
                </div>
                
                <div class="form-group">
                    <label for="edit-age">Age:</label>
                    <input type="number" id="edit-age" value="${patient.age}" required>
                </div>
                
                <div class="form-group">
                    <label for="edit-gender">Gender:</label>
                    <select id="edit-gender" required>
                        <option value="Male" ${patient.gender === 'Male' ? 'selected' : ''}>Male</option>
                        <option value="Female" ${patient.gender === 'Female' ? 'selected' : ''}>Female</option>
                        <option value="Other" ${patient.gender === 'Other' ? 'selected' : ''}>Other</option>
                    </select>
                </div>
                
                <div class="form-group">
                    <label for="edit-phone">Phone Number:</label>
                    <input type="tel" id="edit-phone" value="${patient.phone}" required>
                </div>
                
                <div class="form-group">
                    <label for="edit-email">Email:</label>
                    <input type="email" id="edit-email" value="${patient.email || ''}">
                </div>
                
                <div class="form-group">
                    <label for="edit-condition">Health Condition:</label>
                    <textarea id="edit-condition" rows="3">${patient.condition}</textarea>
                </div>
                
                <div class="form-group">
                    <label for="edit-symptoms">Symptoms:</label>
                    <textarea id="edit-symptoms" rows="3">${patient.symptoms || ''}</textarea>
                </div>
                
                <div class="form-group">
                    <label for="edit-allergies">Allergies:</label>
                    <textarea id="edit-allergies" rows="2">${patient.allergies || ''}</textarea>
                </div>
                
                <div class="form-group">
                    <label for="edit-medical-history">Medical History:</label>
                    <textarea id="edit-medical-history" rows="3">${patient.medicalHistory || ''}</textarea>
                </div>
                
                <div class="modal-footer">
                    <button type="button" onclick="this.closest('.modal').remove()" class="cancel-btn">Cancel</button>
                    <button type="submit" class="save-btn">Save Changes</button>
                </div>
            </form>
        </div>
    `;
    
    document.body.appendChild(modal);
    
    document.getElementById('edit-patient-form').addEventListener('submit', function(e) {
        e.preventDefault();
        
        // Get patients from localStorage
        const patients = JSON.parse(localStorage.getItem('patients') || '[]');
        const patient = patients.find(p => p.id === patientId);
        
        // Also update the patientData array
        const patientInData = patientData.find(p => p.id === patientId);
        
        if (!patient && !patientInData) {
            alert('Patient not found!');
            return;
        }
        
        // Update patient data in both places
        const updatedData = {
            name: document.getElementById('edit-name').value,
            age: parseInt(document.getElementById('edit-age').value),
            gender: document.getElementById('edit-gender').value,
            phone: document.getElementById('edit-phone').value,
            email: document.getElementById('edit-email').value,
            condition: document.getElementById('edit-condition').value,
            symptoms: document.getElementById('edit-symptoms').value,
            allergies: document.getElementById('edit-allergies').value,
            medicalHistory: document.getElementById('edit-medical-history').value
        };
        
        // Update localStorage patient
        Object.assign(patient, updatedData);
        
        // Update patientData array if found
        if (patientInData) {
            Object.assign(patientInData, updatedData);
        }
        
        // Save updated patients to localStorage
        localStorage.setItem('patients', JSON.stringify(patients));
        
        // Close modal and refresh patient details
        modal.remove();
        showPatientDetails(patientId);
        
        alert('Patient details updated successfully!');
    });
    
    // Close modal on outside click
    modal.addEventListener('click', function(e) {
        if (e.target === modal) {
            modal.remove();
        }
    });
}

// Add new treatment function
function addNewTreatment(patientId) {
    console.log('Adding new treatment for patient ID:', patientId);
    
    const modal = document.createElement('div');
    modal.className = 'modal';
    modal.innerHTML = `
        <div class="modal-content">
            <div class="modal-header">
                <h2>Add New Treatment</h2>
                <span class="close" onclick="this.closest('.modal').remove()">&times;</span>
            </div>
            <form id="add-treatment-form" class="patient-form">
                <div class="form-group">
                    <label for="treatment-type">Treatment Type:</label>
                    <select id="treatment-type" required>
                        <option value="">Select Treatment</option>
                        <option value="Panchakarma">Panchakarma</option>
                        <option value="Abhyanga">Abhyanga (Oil Massage)</option>
                        <option value="Shirodhara">Shirodhara</option>
                        <option value="Swedana">Swedana (Steam Therapy)</option>
                        <option value="Nasya">Nasya</option>
                        <option value="Basti">Basti</option>
                        <option value="Virechana">Virechana</option>
                        <option value="Consultation">Consultation</option>
                        <option value="Follow-up">Follow-up</option>
                        <option value="Other">Other</option>
                    </select>
                </div>
                
                <div class="form-group">
                    <label for="treatment-date">Treatment Date:</label>
                    <input type="date" id="treatment-date" value="${new Date().toISOString().split('T')[0]}" required>
                </div>
                
                <div class="form-group">
                    <label for="treatment-doctor">Doctor:</label>
                    <input type="text" id="treatment-doctor" value="Dr. Ayurveda" required>
                </div>
                
                <div class="form-group">
                    <label for="treatment-duration">Duration:</label>
                    <input type="text" id="treatment-duration" placeholder="e.g., 60 minutes" required>
                </div>
                
                <div class="form-group">
                    <label for="treatment-description">Treatment Description:</label>
                    <textarea id="treatment-description" rows="3" placeholder="Detailed description of the treatment..." required></textarea>
                </div>
                
                <div class="form-group">
                    <label for="treatment-medicines">Medicines Prescribed:</label>
                    <textarea id="treatment-medicines" rows="2" placeholder="List of medicines and dosages..."></textarea>
                </div>
                
                <div class="form-group">
                    <label for="treatment-notes">Additional Notes:</label>
                    <textarea id="treatment-notes" rows="2" placeholder="Any additional observations or recommendations..."></textarea>
                </div>
                
                <div class="modal-footer">
                    <button type="button" onclick="this.closest('.modal').remove()" class="cancel-btn">Cancel</button>
                    <button type="submit" class="save-btn">Add Treatment</button>
                </div>
            </form>
        </div>
    `;
    
    document.body.appendChild(modal);
    
    document.getElementById('add-treatment-form').addEventListener('submit', function(e) {
        e.preventDefault();
        console.log('Form submitted for patient ID:', patientId);
        
        // Get patients from localStorage
        const patients = JSON.parse(localStorage.getItem('patients') || '[]');
        console.log('Patients in localStorage:', patients);
        
        const patient = patients.find(p => p.id === patientId);
        console.log('Found patient:', patient);
        
        // Also update the patientData array
        const patientInData = patientData.find(p => p.id === patientId);
        console.log('Found patient in data array:', patientInData);
        
        if (!patient && !patientInData) {
            alert('Patient not found!');
            console.error('Patient not found with ID:', patientId);
            return;
        }
        
        // Initialize treatment history if it doesn't exist
        if (!patient.treatmentHistory) {
            patient.treatmentHistory = [];
        }
        if (patientInData && !patientInData.treatmentHistory) {
            patientInData.treatmentHistory = [];
        }
        
        // Create new treatment record
        const newTreatment = {
            id: Date.now().toString(),
            type: document.getElementById('treatment-type').value,
            date: document.getElementById('treatment-date').value,
            doctor: document.getElementById('treatment-doctor').value,
            duration: document.getElementById('treatment-duration').value,
            description: document.getElementById('treatment-description').value,
            medicines: document.getElementById('treatment-medicines').value,
            notes: document.getElementById('treatment-notes').value,
            addedOn: new Date().toISOString()
        };
        
        console.log('New treatment record:', newTreatment);
        
        // Add to treatment history (most recent first)
        patient.treatmentHistory.unshift(newTreatment);
        if (patientInData) {
            patientInData.treatmentHistory.unshift(newTreatment);
        }
        
        // Update last visit date
        patient.lastVisit = newTreatment.date;
        if (patientInData) {
            patientInData.lastVisit = newTreatment.date;
        }
        
        // Save updated patients to localStorage
        localStorage.setItem('patients', JSON.stringify(patients));
        console.log('Updated patients saved to localStorage');
        
        // Close modal and refresh patient details
        modal.remove();
        showPatientDetails(patientId);
        
        alert('Treatment record added successfully!');
    });
    
    // Close modal on outside click
    modal.addEventListener('click', function(e) {
        if (e.target === modal) {
            modal.remove();
        }
    });
}

function generateAppointmentId() {
    return 'APT' + Date.now().toString().slice(-6);
}

function logout() {
    if (confirm("Are you sure you want to logout?")) {
        window.location.href = '../DoctorPage/doctor-login.html';
    }
}