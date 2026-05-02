-- database/schema.sql
CREATE DATABASE cura_healthcare_db;
\c cura_healthcare_db;

-- Users (for authentication)
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    role VARCHAR(50) CHECK (role IN ('PATIENT', 'DOCTOR', 'ADMIN', 'PHARMACIST')),
    phone VARCHAR(20),
    address TEXT,
    age INTEGER,
    gender VARCHAR(10),
    blood_group VARCHAR(5),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Doctors
CREATE TABLE doctors (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id) ON DELETE CASCADE,
    doctor_id VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    specialization VARCHAR(100),
    email VARCHAR(255),
    phone VARCHAR(20),
    hospital VARCHAR(255),
    location VARCHAR(255),
    qualification TEXT,
    experience_years INTEGER,
    password VARCHAR(255) NOT NULL, -- for direct doctor login (legacy)
    profile_image TEXT,
    available BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Patients
CREATE TABLE patients (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id) ON DELETE SET NULL,
    patient_id VARCHAR(50) UNIQUE NOT NULL, -- Auto-generated patient ID
    full_name VARCHAR(255) NOT NULL,
    age INTEGER,
    gender VARCHAR(10),
    contact_number VARCHAR(20) UNIQUE,
    address TEXT,
    blood_group VARCHAR(5),
    diagnosis TEXT,
    conditions VARCHAR(50),
    last_visit DATE,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL, -- Encrypted password for login
    emergency_contact VARCHAR(20),
    allergies TEXT,
    current_medications TEXT,
    primary_doctor_id INTEGER REFERENCES doctors(id) ON DELETE SET NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Appointments
CREATE TABLE appointments (
    id SERIAL PRIMARY KEY,
    patient_id INTEGER REFERENCES patients(id) ON DELETE CASCADE,
    doctor_id INTEGER REFERENCES doctors(id) ON DELETE CASCADE,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    purpose TEXT,
    status VARCHAR(50) DEFAULT 'Pending',
    consultation_type VARCHAR(50) DEFAULT 'Offline',
    notes TEXT,
    payment_status BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Medications
CREATE TABLE medications (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    dosage VARCHAR(50),
    form VARCHAR(50),
    category VARCHAR(100),
    manufacturer VARCHAR(255),
    price DECIMAL(10,2),
    stock_quantity INTEGER,
    description TEXT,
    prescription_required BOOLEAN DEFAULT false,
    side_effects TEXT,
    image_url TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Prescriptions
CREATE TABLE prescriptions (
    id SERIAL PRIMARY KEY,
    patient_id INTEGER REFERENCES patients(id) ON DELETE CASCADE,
    doctor_id INTEGER REFERENCES doctors(id) ON DELETE CASCADE,
    medication_id INTEGER REFERENCES medications(id),
    dosage VARCHAR(100),
    frequency VARCHAR(100),
    duration VARCHAR(100),
    instructions TEXT,
    prescribed_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expiry_date TIMESTAMP,
    active BOOLEAN DEFAULT true
);

-- Reviews
CREATE TABLE reviews (
    id SERIAL PRIMARY KEY,
    patient_id INTEGER REFERENCES patients(id) ON DELETE CASCADE,
    doctor_id INTEGER REFERENCES doctors(id) ON DELETE CASCADE,
    rating INTEGER CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    review_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Health Metrics (for patient dashboard)
CREATE TABLE health_metrics (
    id SERIAL PRIMARY KEY,
    patient_id INTEGER REFERENCES patients(id) ON DELETE CASCADE,
    heart_rate INTEGER,
    blood_pressure VARCHAR(20),
    sp_o2 INTEGER,
    temperature DECIMAL(4,1),
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Alerts
CREATE TABLE alerts (
    id SERIAL PRIMARY KEY,
    patient_id INTEGER REFERENCES patients(id) ON DELETE CASCADE,
    doctor_id INTEGER REFERENCES doctors(id) ON DELETE CASCADE,
    alert_type VARCHAR(100),
    status VARCHAR(50) DEFAULT 'Active',
    severity VARCHAR(50),
    description TEXT,
    triggered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP
);

-- Indexes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_doctors_doctor_id ON doctors(doctor_id);
CREATE INDEX idx_patients_contact ON patients(contact_number);
CREATE INDEX idx_appointments_doctor_date ON appointments(doctor_id, appointment_date);

-- Hospitals/Clinics
CREATE TABLE hospitals (
    id SERIAL PRIMARY KEY,
    hospital_id VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    address TEXT,
    city VARCHAR(100),
    state VARCHAR(100),
    phone_number VARCHAR(20),
    license_number VARCHAR(100),
    type VARCHAR(50), -- Government, Private, Clinic
    bed_count INTEGER,
    is_verified BOOLEAN DEFAULT false,
    -- Additional hospital bio-data fields
    registration_number VARCHAR(100),
    year_established INTEGER,
    emergency_phone VARCHAR(20),
    ambulance_service BOOLEAN DEFAULT false,
    icu_beds INTEGER,
    operation_theaters INTEGER,
    blood_bank BOOLEAN DEFAULT false,
    pharmacy_24x7 BOOLEAN DEFAULT false,
    diagnostic_lab BOOLEAN DEFAULT false,
    ambulance_phone VARCHAR(20),
    website VARCHAR(255),
    facilities TEXT,
    specialties TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Update doctors table to reference hospital
ALTER TABLE doctors ADD COLUMN hospital_id INTEGER REFERENCES hospitals(id) ON DELETE SET NULL;

-- Password Reset Tokens
CREATE TABLE password_reset_tokens (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    token VARCHAR(255) UNIQUE NOT NULL,
    user_type VARCHAR(50) CHECK (user_type IN ('PATIENT', 'DOCTOR', 'HOSPITAL')),
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_doctors_doctor_id ON doctors(doctor_id);
CREATE INDEX idx_patients_patient_id ON patients(patient_id);
CREATE INDEX idx_patients_email ON patients(email);
CREATE INDEX idx_patients_contact ON patients(contact_number);
CREATE INDEX idx_hospitals_hospital_id ON hospitals(hospital_id);
CREATE INDEX idx_hospitals_email ON hospitals(email);
CREATE INDEX idx_appointments_doctor_date ON appointments(doctor_id, appointment_date);
CREATE INDEX idx_password_reset_email ON password_reset_tokens(email);
CREATE INDEX idx_password_reset_token ON password_reset_tokens(token);