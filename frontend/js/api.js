/**
 * Cura Healthcare — Frontend API Client
 * Connects to Spring Boot backend at http://localhost:9092/api
 * All calls are REAL — no mock data.
 * 
 * IMPORTANT: When frontend is served via Spring Boot at port 9092,
 * use relative path to avoid CORS and file:// URL issues.
 * When opened directly (file://), use full URL.
 */

// Determine API_BASE based on current protocol/origin
const getApiBase = () => {
    const currentOrigin = window.location.origin;
    // If served from Spring Boot (localhost:9092), use relative path
    if (currentOrigin.includes('localhost:9092') || currentOrigin.includes('127.0.0.1:9092')) {
        return '/api';
    }
    // Otherwise use full URL for development server
    return 'http://localhost:9092/api';
};

const API_BASE = getApiBase();

// ─── Storage Helpers ─────────────────────────────────────────────────────────

const Storage = {
    setUser(user)    { localStorage.setItem('cura_user',   JSON.stringify(user)); },
    getUser()        { try { return JSON.parse(localStorage.getItem('cura_user')); } catch { return null; } },
    setDoctor(doc)   { localStorage.setItem('cura_doctor', JSON.stringify(doc));  },
    getDoctor()      { try { return JSON.parse(localStorage.getItem('cura_doctor')); } catch { return null; } },
    setHospital(hos) { localStorage.setItem('cura_hospital', JSON.stringify(hos)); },
    getHospital()    { try { return JSON.parse(localStorage.getItem('cura_hospital')); } catch { return null; } },
    setToken(token)  { localStorage.setItem('cura_token',  token); },
    getToken()       { return localStorage.getItem('cura_token'); },
    setUserRole(role) { localStorage.setItem('cura_user_role', role); },
    getUserRole()    { return localStorage.getItem('cura_user_role'); },
    clear() {
        ['cura_user', 'cura_doctor', 'cura_hospital', 'cura_token', 'cura_user_role'].forEach(k => localStorage.removeItem(k));
    },
    isAuthenticated() { return !!(this.getToken()); },
    isDoctor()        { return !!(this.getDoctor()); },
    isHospital()      { return !!(this.getHospital()); },

    // ─── Role-based Navigation Helpers ───────────────────────────────────────
    getUserRole() {
        // First check explicit role stored during login
        const explicitRole = localStorage.getItem('cura_user_role');
        if (explicitRole) return explicitRole;
        
        // Fallback to checking stored user objects
        const user = this.getUser();
        const doctor = this.getDoctor();
        const hospital = this.getHospital();
        if (doctor) return 'DOCTOR';
        if (hospital) return 'HOSPITAL';
        if (user && user.role) return user.role;
        return null;
    },

    isPatient() {
        const explicitRole = localStorage.getItem('cura_user_role');
        if (explicitRole) return explicitRole === 'PATIENT';
        
        const user = this.getUser();
        return user && user.role === 'PATIENT';
    },

    // Get the assigned doctor for a patient
    getAssignedDoctor() {
        const user = this.getUser();
        return user?.assignedDoctor || null;
    },

    // Get patients assigned to a doctor
    getAssignedPatients() {
        const doctor = this.getDoctor();
        return doctor?.assignedPatients || [];
    },

    // Navigate to the appropriate dashboard based on role
    navigateToDashboard() {
        const role = this.getUserRole();
        if (role === 'DOCTOR') {
            window.location.href = 'doctor-dashboard.html';
        } else if (role === 'HOSPITAL') {
            window.location.href = 'hospital-profile.html';
        } else {
            window.location.href = 'patient-dashboard.html';
        }
    }
};

// ─── Core HTTP Client ─────────────────────────────────────────────────────────

async function _request(endpoint, options = {}) {
    const token = Storage.getToken();
    const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
    if (token) headers['Authorization'] = `Bearer ${token}`;

    const res = await fetch(`${API_BASE}${endpoint}`, { ...options, headers });

    if (!res.ok) {
        let msg = `HTTP ${res.status}`;
        try { 
            const body = await res.text(); 
            try {
                const parsed = JSON.parse(body);
                msg = parsed.message || body || msg;
            } catch {
                msg = body || msg;
            }
        } catch { /* ignore */ }
        throw new Error(msg);
    }

    const ct = res.headers.get('content-type') || '';
    return ct.includes('application/json') ? res.json() : res.text();
}

// ─── API Object (matches ALL Spring controllers exactly) ──────────────────────

const API = {

    // ── Auth (/api/auth) ─────────────────────────────────────────────────────
    login: (email, password) =>
        _request('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),

    patientLogin: (email, password) =>
        _request('/auth/patient-login', { method: 'POST', body: JSON.stringify({ email, password }) }),

    patientIdLogin: (patientId, password) =>
        _request('/auth/patient-id-login', { method: 'POST', body: JSON.stringify({ patientId, password }) }),

    hospitalLogin: (email, password) =>
        _request('/auth/hospital-login', { method: 'POST', body: JSON.stringify({ email, password }) }),

    doctorLogin: (doctorId, password) =>
        _request('/auth/doctor-login', { method: 'POST', body: JSON.stringify({ doctorId, password }) }),

    register: (userData) =>
        _request('/auth/register', { method: 'POST', body: JSON.stringify(userData) }),

    patientRegister: (patientData) =>
        _request('/auth/patient-register', { method: 'POST', body: JSON.stringify(patientData) }),

    hospitalRegister: (hospitalData) =>
        _request('/auth/hospital-register', { method: 'POST', body: JSON.stringify(hospitalData) }),

    forgotPassword: (email, userType) =>
        _request('/auth/forgot-password', { method: 'POST', body: JSON.stringify({ email, userType }) }),

    resetPassword: (token, newPassword) =>
        _request('/auth/reset-password', { method: 'POST', body: JSON.stringify({ token, newPassword }) }),

// ── Hospitals (/api/hospitals) ───────────────────────────────────────────
    getHospitals: ()                   => _request('/hospitals'),
    getHospital: (id)                  => _request(`/hospitals/${id}`),
    updateHospital: (id, data)         => _request(`/hospitals/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    addDoctorToHospital: (hospitalId, doctorData) =>
        _request(`/hospitals/${hospitalId}/doctors`, { method: 'POST', body: JSON.stringify(doctorData) }),
    getHospitalDoctors: (hospitalId)   => _request(`/hospitals/${hospitalId}/doctors`),

    // ── Alerts (/api/alerts) ─────────────────────────────────────────────────
    getAlerts: ()                      => _request('/alerts'),
    getAlertsByPatient: (patientId)    => _request(`/alerts/patient/${patientId}`),
    getActiveAlertsByPatient: (patientId) => _request(`/alerts/patient/${patientId}/active`),
    getAlertsByStatus: (status)        => _request(`/alerts/status/${status}`),
    createAlert: (data)                => _request('/alerts', { method: 'POST', body: JSON.stringify(data) }),
    updateAlertStatus: (id, status)    => _request(`/alerts/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }),
    deleteAlert: (id)                  => _request(`/alerts/${id}`, { method: 'DELETE' }),

// ── Doctors (/api/doctors) ───────────────────────────────────────────────
    getDoctors: ()                     => _request('/doctors'),
    getDoctor:  (id)                   => _request(`/doctors/${id}`),
    getDoctorByDoctorId: (doctorId)    => _request(`/doctors/doctor-id/${doctorId}`),
    getDoctorsBySpec: (spec)           => _request(`/doctors/specialization/${encodeURIComponent(spec)}`),
    searchDoctors: (name, specialization, hospital, availableOnly = true) => {
        let url = '/doctors/search?';
        const params = [];
        if (name && name.trim()) params.push(`name=${encodeURIComponent(name.trim())}`);
        if (specialization && specialization !== 'all') params.push(`specialization=${encodeURIComponent(specialization)}`);
        if (hospital && hospital !== 'all') params.push(`hospital=${encodeURIComponent(hospital)}`);
        params.push(`availableOnly=${availableOnly}`);
        return _request(url + params.join('&'));
    },
    getAvailableDoctors: (spec, date, time, hospital) => {
        let url = `/doctors/available?specialization=${encodeURIComponent(spec || '')}&date=${date}&time=${time}`;
        if (hospital && hospital !== 'all') url += `&hospital=${encodeURIComponent(hospital)}`;
        return _request(url);
    },
    createDoctor: (data)               => _request('/doctors', { method: 'POST', body: JSON.stringify(data) }),
    updateDoctor: (id, data)           => _request(`/doctors/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    deleteDoctor: (id)                 => _request(`/doctors/${id}`, { method: 'DELETE' }),

    // ── Patients (/api/patients) ─────────────────────────────────────────────
    getPatients: ()                    => _request('/patients'),
    getPatient:  (id)                  => _request(`/patients/${id}`),
    getPatientsByDoctor: (doctorId)    => _request(`/patients/doctor/${doctorId}`),
    getPatientsByCondition: (cond)     => _request(`/patients/condition/${encodeURIComponent(cond)}`),
    searchPatients: (name)             => _request(`/patients/search?name=${encodeURIComponent(name)}`),
    createPatient: (data)              => _request('/patients', { method: 'POST', body: JSON.stringify(data) }),
    updatePatient: (id, data)          => _request(`/patients/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    deletePatient: (id)                => _request(`/patients/${id}`, { method: 'DELETE' }),

    // ── Appointments (/api/appointments) ────────────────────────────────────
    getAppointments: ()                => _request('/appointments'),
    getAppointment:  (id)              => _request(`/appointments/${id}`),
    getAppointmentsByDoctor: (id)      => _request(`/appointments/doctor/${id}`),
    getTodayAppointmentsByDoctor: (id) => _request(`/appointments/doctor/${id}/today`),
    getUpcomingAppointmentsByDoctor: (id) => _request(`/appointments/doctor/${id}/upcoming`),
    getAppointmentsByDoctorAndStatus: (id, status) => _request(`/appointments/doctor/${id}/status/${status}`),
    getAppointmentsByPatient: (id)     => _request(`/appointments/patient/${id}`),
    getAppointmentsByDate: (date)      => _request(`/appointments/date/${date}`),
    getAvailableSlots: (doctorId, date) => _request(`/appointments/doctor/${doctorId}/available-slots?date=${date}`),
    bookAppointment: (data)            => _request('/appointments', { method: 'POST', body: JSON.stringify(data) }),
    createAppointment: (data)          => _request('/appointments', { method: 'POST', body: JSON.stringify(data) }),
    updateAppointment: (id, data)      => _request(`/appointments/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    updateAppointmentStatus: (id, status) =>
        _request(`/appointments/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) }),
    deleteAppointment: (id)            => _request(`/appointments/${id}`, { method: 'DELETE' }),
    getPatientAppointmentHistory: (id, from, to) => _request(`/appointments/patient/${id}/history?from=${from}&to=${to}`),
    getDoctorAppointmentHistory: (id, from, to)  => _request(`/appointments/doctor/${id}/history?from=${from}&to=${to}`),

    // ── Medications (/api/medications) ───────────────────────────────────────
    getMedications: ()                 => _request('/medications'),
    getMedication:  (id)               => _request(`/medications/${id}`),
    getMedicationsByCategory: (cat)    => _request(`/medications/category/${encodeURIComponent(cat)}`),
    createMedication: (data)           => _request('/medications', { method: 'POST', body: JSON.stringify(data) }),
    updateMedication: (id, data)       => _request(`/medications/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    deleteMedication: (id)             => _request(`/medications/${id}`, { method: 'DELETE' }),

    // ── Prescriptions (/api/prescriptions) ──────────────────────────────────
    getPrescriptions: ()               => _request('/prescriptions'),
    getPrescriptionsByPatient: (id)    => _request(`/prescriptions/patient/${id}`),
    getPrescriptionsByDoctor: (id)     => _request(`/prescriptions/doctor/${id}`),
    getActivePrescriptionsByPatient: (id) => _request(`/prescriptions/patient/${id}/active`),
    createPrescription: (data)         => _request('/prescriptions', { method: 'POST', body: JSON.stringify(data) }),
    updatePrescription: (id, data)     => _request(`/prescriptions/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
    deletePrescription: (id)           => _request(`/prescriptions/${id}`, { method: 'DELETE' }),

    // ── Health Metrics (/api/health-metrics) ─────────────────────────────────
    getLatestMetrics: (patientId)      => _request(`/health-metrics/patient/${patientId}/latest`),
    getHealthMetrics: (patientId)      => _request(`/health-metrics/patient/${patientId}/latest`),

    // ── Notifications (/api/notifications) ──────────────────────────────────
    getNotifications: (role, id)       => _request(`/notifications/${role}/${id}`),
    getUnreadNotifications: (role, id) => _request(`/notifications/${role}/${id}/unread`),
    markNotificationRead: (id)         => _request(`/notifications/${id}/read`, { method: 'PATCH' }),
    markAllNotificationsRead: (role, id) => _request(`/notifications/${role}/${id}/read-all`, { method: 'PATCH' }),

    // ── Reviews (/api/reviews) ────────────────────────────────────────────────
    getReviewsByDoctor: (doctorId)     => _request(`/reviews/doctor/${doctorId}`),
    getReviewsByHospital: (hospitalId) => _request(`/reviews/hospital/${hospitalId}`),
    getReviewsByPatient: (patientId)   => _request(`/reviews/patient/${patientId}`),
    getAlertsByPatient: (patientId) => _request(`/alerts/patient/${patientId}`),
    getAlertsByDoctor: (doctorId)   => _request(`/alerts/doctor/${doctorId}`),
    createReview: (data)               => _request('/reviews', { method: 'POST', body: JSON.stringify(data) }),
};

// ─── Auth helpers (global) ───────────────────────────────────────────────────

function logout() {
    Storage.clear();
    window.location.href = 'login.html';
}

function isAuthenticated() {
    return Storage.isAuthenticated();
}

// ─── Toast / Notification ────────────────────────────────────────────────────

const UI = {
    showToast(message, type = 'info') {
        document.querySelectorAll('.cura-toast').forEach(t => t.remove());
        const toast = document.createElement('div');
        const colors = {
            success: { bg: '#166534', border: '#16a34a' },
            error:   { bg: '#7f1d1d', border: '#dc2626' },
            warning: { bg: '#78350f', border: '#d97706' },
            info:    { bg: '#1e3a5f', border: '#527a7a'  }
        };
        const icons = {
            success: 'fa-check-circle',
            error:   'fa-exclamation-circle',
            warning: 'fa-exclamation-triangle',
            info:    'fa-info-circle'
        };
        const c = colors[type] || colors.info;
        toast.className = 'cura-toast';
        toast.style.cssText = `
            position:fixed;bottom:1.5rem;right:1.5rem;z-index:9999;
            background:${c.bg};color:#fff;border:1px solid ${c.border};
            border-radius:0.75rem;padding:0.875rem 1.25rem;
            display:flex;align-items:center;gap:0.625rem;
            font-size:0.875rem;font-weight:500;font-family:inherit;
            box-shadow:0 8px 24px rgba(0,0,0,0.25);
            animation:slideInRight 0.3s ease;max-width:22rem;`;
        toast.innerHTML = `<i class="fas ${icons[type] || icons.info}" style="flex-shrink:0;"></i><span>${message}</span>`;
        document.body.appendChild(toast);
        setTimeout(() => toast.remove(), 4000);
    },
    showSuccess(msg) { this.showToast(msg, 'success'); },
    showError(msg)   { this.showToast(msg, 'error');   },
    showWarning(msg) { this.showToast(msg, 'warning'); },
    showInfo(msg)    { this.showToast(msg, 'info');    },
    formatDate(d)    {
        if (!d) return '—';
        return new Date(d).toLocaleDateString('en-IN', { year:'numeric', month:'long', day:'numeric' });
    },
    getStatusClass(status) {
        const map = {
            'Confirmed': 'status-confirmed', 'Pending': 'status-pending',
            'Cancelled': 'status-cancelled', 'Emergency': 'status-emergency',
            'Scheduled': 'status-scheduled', 'Active': 'status-confirmed',
            'Resolved': 'status-confirmed',  'Stable': 'status-confirmed',
            'Critical': 'status-emergency',  'Moderate': 'status-pending'
        };
        return map[status] || 'status-pending';
    }
};

// ─── Route Guard ─────────────────────────────────────────────────────────────

document.addEventListener('DOMContentLoaded', () => {
    const protectedPages = [
        'dashboard', 'appointments', 'medications', 'profile', 'alerts',
        'doctor-dashboard', 'patients', 'online-consult', 'reviews', 'emergency', 'notifications'
    ];
    const page = window.location.pathname.split('/').pop().replace('.html', '');
    if (protectedPages.includes(page) && !Storage.isAuthenticated()) {
        window.location.href = 'login.html';
    }
});

// ─── Globals ──────────────────────────────────────────────────────────────────

window.API      = API;
window.api      = API;
window.Storage  = Storage;
window.UI       = UI;
window.logout   = logout;
window.isAuthenticated = isAuthenticated;

// ─── Real-time Synchronization (Polling) ───────────────────────────────────
let _lastUnreadCount = -1;
let _pollInterval = null;

async function syncDashboardData() {
    if (!Storage.isAuthenticated()) return;
    
    const role = Storage.getUserRole();
    let id = null;
    
    // Get correct ID based on role
    if (role === 'PATIENT') {
        const user = Storage.getUser();
        if (user) id = user.id;
    } else if (role === 'DOCTOR') {
        const doctor = Storage.getDoctor();
        if (doctor) id = doctor.id;
    } else if (role === 'HOSPITAL') {
        const hospital = Storage.getHospital();
        if (hospital) id = hospital.id;
    }
    
    if (!id || !role) return;

    try {
        const unread = await API.getUnreadNotifications(role, id);
        const count = unread ? unread.length : 0;
        
        // Update the notification badge across all pages
        const badge = document.getElementById('navAlertBadge') || document.getElementById('alertBadge');
        if (badge) {
            badge.style.display = count > 0 ? 'block' : 'none';
        }
        
        
        // If we have NEW notifications (count increased), refresh the dashboard data seamlessly
        if (_lastUnreadCount !== -1 && count > _lastUnreadCount) {
            console.log('New notification detected, syncing real-time data...');
            // Trigger global refresh events or call known global functions
            if (typeof loadMyAppointments === 'function') loadMyAppointments();
            if (typeof loadMyPrescriptions === 'function') loadMyPrescriptions();
            if (typeof loadSchedule === 'function' && typeof window.todayApts !== 'undefined') {
                // For doctor-dashboard, it's safer to reload everything
                if (typeof loadDashboardData === 'function') loadDashboardData();
            }
            if (typeof loadRecentPrescriptions === 'function') loadRecentPrescriptions();
            if (typeof loadAppointments === 'function') loadAppointments();
            if (typeof loadScheduleData === 'function') loadScheduleData();
        }
        
        _lastUnreadCount = count;
    } catch (e) {
        // Silently fail polling to prevent console spam on network errors
    }
}

// Start polling every 3 seconds if authenticated
if (typeof window !== 'undefined') {
    window.addEventListener('load', () => {
        if (Storage.isAuthenticated()) {
            setTimeout(syncDashboardData, 1000); // Initial sync
            _pollInterval = setInterval(syncDashboardData, 3000); // Poll every 3s
        }
    });
}
