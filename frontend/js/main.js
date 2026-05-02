/**
 * Cura Healthcare — main.js
 *
 * This file sets up page-level form handlers and utility functions.
 * ALL network calls go through window.API, window.Storage, window.UI, window.logout
 * which are defined in js/api.js (loaded before this file on every page).
 *
 * Backend: Spring Boot at http://localhost:9092/api
 */

'use strict';

// ─── Compatibility shims so old code that references USE_MOCK_DATA doesn't break
const USE_MOCK_DATA = false;

// ─── Page-init helper ──────────────────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {

    // Set min date on any date pickers
    document.querySelectorAll('input[type="date"]').forEach(el => {
        el.min = new Date().toISOString().split('T')[0];
    });

    setupFormHandlers();
});

// ─── Form Event Handlers ───────────────────────────────────────────────────────
function setupFormHandlers() {

    // ── Patient Login form (login.html uses its own inline handler, skip) ──

    // ── Doctor Login form (doctor-login.html) ─────────────────────────────────
    const doctorLoginForm = document.querySelector('#doctorLoginForm');
    if (doctorLoginForm && !doctorLoginForm.dataset.bound) {
        doctorLoginForm.dataset.bound = '1';
        doctorLoginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const doctorId   = document.querySelector('#doctorId')?.value?.trim()   || '';
            const doctorName = document.querySelector('#doctorName')?.value?.trim() || '';
            const password   = document.querySelector('#password')?.value           || '';
            const btn        = doctorLoginForm.querySelector('button[type="submit"]');
            const orig       = btn.innerHTML;
            btn.disabled = true;
            btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Signing in…';
            try {
                const data = await API.doctorLogin(doctorId, doctorName, password);
const doc  = data.doctor || data;
                Storage.setDoctor(doc);
                Storage.setToken(data.token || 'jwt-' + Date.now());
                // Explicitly set role type to distinguish from other user types
                localStorage.setItem('cura_user_role', 'DOCTOR');
                UI.showSuccess('Login successful! Redirecting…');
                setTimeout(() => window.location.href = 'doctor-dashboard.html', 900);
            } catch (err) {
                const errEl = document.querySelector('#loginError');
                if (errEl) {
                    errEl.innerHTML = `<i class="fas fa-exclamation-circle" style="margin-right:0.4rem;"></i>${err.message || 'Invalid credentials'}`;
                    errEl.style.display = 'flex';
                } else {
                    UI.showError(err.message || 'Login failed. Please try again.');
                }
                btn.disabled = false;
                btn.innerHTML = orig;
            }
        });
    }

    // ── Sign-up form (signup.html) ────────────────────────────────────────────
    const signupForm = document.querySelector('#signupForm');
    if (signupForm && !signupForm.dataset.bound) {
        signupForm.dataset.bound = '1';
        signupForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const fullName        = document.querySelector('#fullName')?.value?.trim();
            const email           = document.querySelector('#email')?.value?.trim();
            const password        = document.querySelector('#password')?.value;
            const confirmPassword = document.querySelector('#confirmPassword')?.value;
            const errEl           = document.querySelector('#signupError');
            if (errEl) errEl.style.display = 'none';

            if (!fullName || !email || !password) {
                showFormError(errEl, 'Please fill in all fields.'); return;
            }
            if (password !== confirmPassword) {
                showFormError(errEl, 'Passwords do not match.'); return;
            }
            if (password.length < 6) {
                showFormError(errEl, 'Password must be at least 6 characters.'); return;
            }
            const btn  = document.querySelector('#signupBtn');
            const orig = btn?.innerHTML;
            if (btn) { btn.disabled = true; btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Creating…'; }
            try {
                await API.register({ email, password, fullName, role: 'PATIENT' });
                UI.showSuccess('Account created! Please sign in.');
                setTimeout(() => window.location.href = 'login.html', 1200);
            } catch (err) {
                showFormError(errEl, err.message || 'Signup failed. Please try again.');
                if (btn) { btn.disabled = false; btn.innerHTML = orig; }
            }
        });
    }

    // ── Patient registration form ──────────────────────────────────────────────
    const registrationForm = document.querySelector('#registrationForm');
    if (registrationForm && !registrationForm.dataset.bound) {
        registrationForm.dataset.bound = '1';
        registrationForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const patientData = {
                fullName:      document.querySelector('#fullName')?.value,
                age:           parseInt(document.querySelector('#age')?.value) || null,
                contactNumber: document.querySelector('#contactNumber')?.value,
                gender:        document.querySelector('#gender')?.value,
                address:       document.querySelector('#address')?.value,
                bloodGroup:    document.querySelector('#bloodGroup')?.value
            };
            if (!patientData.fullName || !patientData.contactNumber) {
                UI.showError('Please fill in all required fields.'); return;
            }
            const btn  = registrationForm.querySelector('button[type="submit"]');
            const orig = btn.innerHTML;
            btn.disabled = true;
            btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Registering…';
            try {
                await API.createPatient(patientData);
                UI.showSuccess('Registration successful! Redirecting…');
                setTimeout(() => window.location.href = 'login.html', 1500);
            } catch (err) {
                UI.showError(err.message || 'Registration failed. Please try again.');
                btn.disabled = false;
                btn.innerHTML = orig;
            }
        });
    }

    // ── Appointment form (book-appointments.html legacy form) ─────────────────
    const appointmentForm = document.querySelector('#appointmentForm');
    if (appointmentForm && !appointmentForm.dataset.bound) {
        appointmentForm.dataset.bound = '1';
        loadDoctorsIntoSelect();   // populate doctor <select>
        appointmentForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const appointmentData = {
                patientName:     document.querySelector('#fullName')?.value,
                age:             parseInt(document.querySelector('#age')?.value) || null,
                gender:          document.querySelector('#gender')?.value,
                contactNumber:   document.querySelector('#contactNumber')?.value,
                doctorId:        document.querySelector('#doctor')?.value,
                appointmentDate: document.querySelector('#appointmentDate')?.value,
                appointmentTime: '10:00',
                purpose:         document.querySelector('#purpose')?.value,
                status:          'Pending'
            };
            const btn  = appointmentForm.querySelector('button[type="submit"]');
            const orig = btn.innerHTML;
            btn.disabled = true;
            btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Booking…';
            try {
                await API.createAppointment(appointmentData);
                UI.showSuccess('Appointment booked successfully!');
                setTimeout(() => window.location.href = 'dashboard.html', 1500);
            } catch (err) {
                UI.showError(err.message || 'Failed to book appointment.');
                btn.disabled = false;
                btn.innerHTML = orig;
            }
        });
    }
}

// ─── Populate doctor <select> from real API ───────────────────────────────────
async function loadDoctorsIntoSelect() {
    const sel = document.querySelector('#doctor');
    if (!sel) return;
    try {
        const doctors = await API.getDoctors();
        sel.innerHTML = '<option value="">Select Doctor</option>' +
            doctors.map(d => `<option value="${d.id}">Dr. ${d.name} — ${d.specialization || ''}</option>`).join('');
    } catch (err) {
        console.error('Could not load doctors from API:', err);
        // Leave the select with whatever default options the HTML has
    }
}

// ─── Utility: show error in a form error element ──────────────────────────────
function showFormError(el, msg) {
    if (el) {
        el.innerHTML = `<i class="fas fa-exclamation-circle" style="margin-right:0.4rem;"></i>${msg}`;
        el.style.display = 'flex';
    } else {
        UI.showError(msg);
    }
}

// ─── Expose globally ──────────────────────────────────────────────────────────
window.USE_MOCK_DATA = false;
window.loadDoctorsIntoSelect = loadDoctorsIntoSelect;