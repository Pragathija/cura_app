package com.cura.controller;

import com.cura.model.Hospital;
import com.cura.model.Patient;
import com.cura.model.User;
import com.cura.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * Universal login - auto-detects user type (patient, doctor, hospital)
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String identifier = credentials.get("email");
        if (identifier == null || identifier.isEmpty()) {
            identifier = credentials.get("patientId");
        }
        if (identifier == null || identifier.isEmpty()) {
            identifier = credentials.get("hospitalId");
        }
        return authService.login(identifier, credentials.get("password"));
    }
    
    /**
     * Patient login - explicit endpoint with email
     */
    @PostMapping("/patient-login")
    public ResponseEntity<?> patientLogin(@RequestBody Map<String, String> credentials) {
        return authService.patientLogin(credentials.get("email"), credentials.get("password"));
    }
    
    /**
     * Patient login with patient ID
     */
    @PostMapping("/patient-id-login")
    public ResponseEntity<?> patientLoginById(@RequestBody Map<String, String> credentials) {
        return authService.patientLoginById(credentials.get("patientId"), credentials.get("password"));
    }
    
    /**
     * Hospital login - explicit endpoint
     */
    @PostMapping("/hospital-login")
    public ResponseEntity<?> hospitalLogin(@RequestBody Map<String, String> credentials) {
        return authService.hospitalLogin(credentials.get("email"), credentials.get("password"));
    }
    
    /**
     * Doctor login - uses doctorId and password
     */
    @PostMapping("/doctor-login")
    public ResponseEntity<?> doctorLogin(@RequestBody Map<String, String> credentials) {
        return authService.doctorLogin(
            credentials.get("doctorId"), 
            credentials.get("password")
        );
    }
    
    /**
     * Patient registration with auto-generated patient ID
     */
    @PostMapping("/patient-register")
    public ResponseEntity<?> registerPatient(@RequestBody Patient patient) {
        return authService.registerPatient(patient);
    }
    
    /**
     * Hospital/Clinic registration with auto-generated hospital ID
     */
    @PostMapping("/hospital-register")
    public ResponseEntity<?> registerHospital(@RequestBody Hospital hospital) {
        return authService.registerHospital(hospital);
    }
    
    /**
     * Legacy user registration (for backward compatibility)
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        return authService.register(user);
    }
    
    /**
     * Forgot Password - Send reset link to email
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        return authService.forgotPassword(
            request.get("email"),
            request.get("userType")
        );
    }
    
    /**
     * Reset Password using token
     */
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        return authService.resetPassword(
            request.get("token"),
            request.get("newPassword")
        );
    }
}