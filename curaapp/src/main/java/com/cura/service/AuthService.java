package com.cura.service;

import com.cura.model.Doctor;
import com.cura.model.Hospital;
import com.cura.model.Patient;
import com.cura.model.User;
import com.cura.model.PasswordResetToken;
import com.cura.repository.DoctorRepository;
import com.cura.repository.PatientRepository;
import com.cura.repository.UserRepository;
import com.cura.repository.PasswordResetTokenRepository;
import com.cura.repository.HospitalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private DoctorRepository doctorRepository;
    
    @Autowired
    private PatientRepository patientRepository;
    
    @Autowired
    private HospitalRepository hospitalRepository;
    
    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;
    
    @Autowired
    private JavaMailSender mailSender;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    private static int patientCounter = 0;

    private String generatePatientId() {
        patientCounter++;
        return "PAT-" + System.currentTimeMillis() + "-" + String.format("%04d", patientCounter % 10000);
    }

    public ResponseEntity<?> patientLogin(String email, String password) {
        Optional<Patient> patientOpt = patientRepository.findByEmail(email);
        
        if (patientOpt.isPresent()) {
            Patient patient = patientOpt.get();
            if (passwordEncoder.matches(password, patient.getPassword())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Patient login successful");
                response.put("patient", patient);
                response.put("patientId", patient.getPatientId());
                response.put("token", generatePatientToken(patient));
                return ResponseEntity.ok(response);
            }
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Invalid patient credentials");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
    
    public ResponseEntity<?> patientLoginById(String patientId, String password) {
        Optional<Patient> patientOpt = patientRepository.findByPatientId(patientId);
        
        if (patientOpt.isPresent()) {
            Patient patient = patientOpt.get();
            if (passwordEncoder.matches(password, patient.getPassword())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Patient login successful");
                response.put("patient", patient);
                response.put("patientId", patient.getPatientId());
                response.put("token", generatePatientToken(patient));
                return ResponseEntity.ok(response);
            }
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Invalid patient credentials");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
    
    public ResponseEntity<?> hospitalLogin(String email, String password) {
        Optional<Hospital> hospitalOpt = hospitalRepository.findByEmail(email);
        
        if (hospitalOpt.isPresent()) {
            Hospital hospital = hospitalOpt.get();
            if (passwordEncoder.matches(password, hospital.getPassword())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Hospital login successful");
                response.put("hospital", hospital);
                response.put("hospitalId", hospital.getHospitalId());
                response.put("token", "hospital-token-" + hospital.getId());
                return ResponseEntity.ok(response);
            }
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Invalid hospital credentials");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
    
    public ResponseEntity<?> doctorLogin(String doctorId, String password) {
        Optional<Doctor> doctorOpt = doctorRepository.findByDoctorId(doctorId);
        
        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            if (passwordEncoder.matches(password, doctor.getPassword())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Doctor login successful");
                response.put("doctor", doctor);
                response.put("doctorId", doctor.getDoctorId());
                response.put("token", generateDoctorToken(doctor));
                return ResponseEntity.ok(response);
            }
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Invalid doctor credentials");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    public ResponseEntity<?> login(String identifier, String password) {
        Optional<Patient> patientOpt = patientRepository.findByEmail(identifier);
        if (patientOpt.isPresent()) {
            Patient patient = patientOpt.get();
            if (passwordEncoder.matches(password, patient.getPassword())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Login successful");
                response.put("user", patient);
                response.put("userType", "PATIENT");
                response.put("patientId", patient.getPatientId());
                response.put("token", generatePatientToken(patient));
                return ResponseEntity.ok(response);
            }
        }
        
        patientOpt = patientRepository.findByPatientId(identifier);
        if (patientOpt.isPresent()) {
            Patient patient = patientOpt.get();
            if (passwordEncoder.matches(password, patient.getPassword())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Login successful");
                response.put("user", patient);
                response.put("userType", "PATIENT");
                response.put("patientId", patient.getPatientId());
                response.put("token", generatePatientToken(patient));
                return ResponseEntity.ok(response);
            }
        }

        Optional<Doctor> doctorOpt = doctorRepository.findByDoctorId(identifier);
        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            if (passwordEncoder.matches(password, doctor.getPassword())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Login successful");
                response.put("user", doctor);
                response.put("userType", "DOCTOR");
                response.put("doctorId", doctor.getDoctorId());
                response.put("token", generateDoctorToken(doctor));
                return ResponseEntity.ok(response);
            }
        }
        
        // Try hospital login
        Optional<Hospital> hospitalOpt = hospitalRepository.findByEmail(identifier);
        if (hospitalOpt.isPresent()) {
            Hospital hospital = hospitalOpt.get();
            if (passwordEncoder.matches(password, hospital.getPassword())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Login successful");
                response.put("user", hospital);
                response.put("userType", "HOSPITAL");
                response.put("hospitalId", hospital.getHospitalId());
                response.put("token", "hospital-token-" + hospital.getId());
                return ResponseEntity.ok(response);
            }
        }
        
        // Try hospital login by hospitalId
        hospitalOpt = hospitalRepository.findByHospitalId(identifier);
        if (hospitalOpt.isPresent()) {
            Hospital hospital = hospitalOpt.get();
            if (passwordEncoder.matches(password, hospital.getPassword())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Login successful");
                response.put("user", hospital);
                response.put("userType", "HOSPITAL");
                response.put("hospitalId", hospital.getHospitalId());
                response.put("token", "hospital-token-" + hospital.getId());
                return ResponseEntity.ok(response);
            }
        }
        
        // Try legacy user login
        Optional<User> userOpt = userRepository.findByEmail(identifier);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(password, user.getPassword())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Login successful");
                response.put("user", user);
                response.put("userType", user.getRole());
                response.put("token", generateToken(user));
                return ResponseEntity.ok(response);
            }
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Invalid credentials");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
    
    /**
     * Patient Registration with auto-generated patient ID
     */
    public ResponseEntity<?> registerPatient(Patient patient) {
        if (patientRepository.findByEmail(patient.getEmail()).isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Email already exists");
            return ResponseEntity.badRequest().body(response);
        }
        
        // Generate unique patient ID
        String patientId = generatePatientId();
        patient.setPatientId(patientId);
        patient.setPassword(passwordEncoder.encode(patient.getPassword()));
        
        Patient savedPatient = patientRepository.save(patient);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Patient registration successful");
        response.put("patientId", patientId);
        response.put("patient", savedPatient);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Hospital/Clinic Registration with auto-generated hospital ID
     */
    public ResponseEntity<?> registerHospital(Hospital hospital) {
        if (hospitalRepository.existsByEmail(hospital.getEmail())) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Email already exists");
            return ResponseEntity.badRequest().body(response);
        }
        
        // Generate unique hospital ID
        String hospitalId = "HOSP-" + System.currentTimeMillis();
        hospital.setHospitalId(hospitalId);
        hospital.setPassword(passwordEncoder.encode(hospital.getPassword()));
        
        Hospital savedHospital = hospitalRepository.save(hospital);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Hospital registration successful");
        response.put("hospitalId", hospitalId);
        response.put("hospital", savedHospital);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Legacy user registration (for backward compatibility)
     */
    public ResponseEntity<?> register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Email already exists");
            return ResponseEntity.badRequest().body(response);
        }
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Registration successful");
        response.put("user", savedUser);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Forgot Password - Send reset link to email
     */
    public ResponseEntity<?> forgotPassword(String email, String userType) {
        String foundUserType = null;
        Optional<?> userOpt = null;
        
        // Determine user type and find user
        if (userType == null || userType.isEmpty()) {
            // Auto-detect user type
            userOpt = patientRepository.findByEmail(email);
            if (userOpt.isPresent()) {
                foundUserType = "PATIENT";
            } else {
                userOpt = doctorRepository.findByEmail(email);
                if (userOpt.isPresent()) {
                    foundUserType = "DOCTOR";
                } else {
                    userOpt = hospitalRepository.findByEmail(email);
                    if (userOpt.isPresent()) {
                        foundUserType = "HOSPITAL";
                    }
                }
            }
        } else {
            foundUserType = userType.toUpperCase();
            switch (foundUserType) {
                case "PATIENT":
                    userOpt = patientRepository.findByEmail(email);
                    break;
                case "DOCTOR":
                    userOpt = doctorRepository.findByEmail(email);
                    break;
                case "HOSPITAL":
                    userOpt = hospitalRepository.findByEmail(email);
                    break;
                default:
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("message", "Invalid user type");
                    return ResponseEntity.badRequest().body(response);
            }
        }
        
        if (userOpt == null || !userOpt.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "User not found with this email");
            return ResponseEntity.badRequest().body(response);
        }
        
        // Generate reset token
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setEmail(email);
        resetToken.setToken(token);
        resetToken.setUserType(foundUserType);
        resetToken.setExpiresAt(LocalDateTime.now().plusHours(24));
        resetToken.setUsed(false);
        
        passwordResetTokenRepository.save(resetToken);
        
        // Send email (in production, configure mail server)
        try {
            System.out.println("--------------------------------------------------");
            System.out.println("PASSWORD RESET REQUESTED");
            System.out.println("Email: " + email);
            System.out.println("Token: " + token);
            System.out.println("--------------------------------------------------");

            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(email);
            mail.setSubject("Cura Healthcare - Password Reset");
            mail.setText("Dear User,\n\n" +
                "You requested a password reset for your Cura Healthcare account.\n" +
                "Use the following token to reset your password: " + token + "\n\n" +
                "This token will expire in 24 hours.\n\n" +
                "If you did not request this, please ignore this email.\n\n" +
                "Best regards,\nCura Healthcare Team");
            mail.setFrom("noreply@curahealthcare.com");
            mailSender.send(mail); // Email sending enabled
            System.out.println("Email sent successfully to " + email);
        } catch (Exception e) {
            // Log error but don't expose to user
            System.err.println("Email sending failed: " + e.getMessage());
            System.err.println("WORKAROUND: Use the token logged above to proceed with testing.");
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Password reset link sent to your email");
        response.put("token", token); // For testing purposes - remove in production
        return ResponseEntity.ok(response);
    }
    
    /**
     * Reset Password using token
     */
    public ResponseEntity<?> resetPassword(String token, String newPassword) {
        Optional<PasswordResetToken> tokenOpt = passwordResetTokenRepository.findByToken(token);
        
        if (tokenOpt.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Invalid token");
            return ResponseEntity.badRequest().body(response);
        }
        
        PasswordResetToken resetToken = tokenOpt.get();
        
        if (resetToken.getUsed()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Token already used");
            return ResponseEntity.badRequest().body(response);
        }
        
        if (resetToken.isExpired()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Token expired");
            return ResponseEntity.badRequest().body(response);
        }
        
        String email = resetToken.getEmail();
        String userType = resetToken.getUserType();
        boolean updated = false;
        
        // Update password based on user type
        switch (userType) {
            case "PATIENT":
                Optional<Patient> patientOpt = patientRepository.findByEmail(email);
                if (patientOpt.isPresent()) {
                    Patient patient = patientOpt.get();
                    patient.setPassword(passwordEncoder.encode(newPassword));
                    patientRepository.save(patient);
                    updated = true;
                }
                break;
            case "DOCTOR":
                Optional<Doctor> doctorOpt = doctorRepository.findByEmail(email);
                if (doctorOpt.isPresent()) {
                    Doctor doctor = doctorOpt.get();
                    doctor.setPassword(passwordEncoder.encode(newPassword));
                    doctorRepository.save(doctor);
                    updated = true;
                }
                break;
            case "HOSPITAL":
                Optional<Hospital> hospitalOpt = hospitalRepository.findByEmail(email);
                if (hospitalOpt.isPresent()) {
                    Hospital hospital = hospitalOpt.get();
                    hospital.setPassword(passwordEncoder.encode(newPassword));
                    hospitalRepository.save(hospital);
                    updated = true;
                }
                break;
        }
        
        if (updated) {
            resetToken.setUsed(true);
            passwordResetTokenRepository.save(resetToken);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Password reset successful");
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "User not found");
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    private String generateToken(User user) {
        return "jwt-token-" + user.getId();
    }
    
    private String generatePatientToken(Patient patient) {
        return "jwt-token-patient-" + patient.getId();
    }
    
    private String generateDoctorToken(Doctor doctor) {
        return "jwt-token-doctor-" + doctor.getId();
    }
}