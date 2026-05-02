package com.cura.service;

import com.cura.model.Doctor;
import com.cura.model.Hospital;
import com.cura.repository.DoctorRepository;
import com.cura.repository.HospitalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class HospitalService {
    
    @Autowired
    private HospitalRepository hospitalRepository;
    
    @Autowired
    private DoctorRepository doctorRepository;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    // Counter for doctor ID generation per hospital
    private Map<String, AtomicInteger> doctorCounters = new HashMap<>();
    
    public ResponseEntity<?> registerHospital(Hospital hospital) {
        if (hospitalRepository.existsByEmail(hospital.getEmail())) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Email already exists");
            return ResponseEntity.badRequest().body(response);
        }
        
        // Generate hospital ID
        String hospitalId = "HOSP-" + System.currentTimeMillis();
        hospital.setHospitalId(hospitalId);
        hospital.setPassword(passwordEncoder.encode(hospital.getPassword()));
        
        Hospital savedHospital = hospitalRepository.save(hospital);
        doctorCounters.put(hospitalId, new AtomicInteger(0));
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Hospital registration successful");
        response.put("hospitalId", hospitalId);
        response.put("hospital", savedHospital);
        return ResponseEntity.ok(response);
    }
    
    public ResponseEntity<?> loginHospital(String email, String password) {
        Optional<Hospital> hospitalOpt = hospitalRepository.findByEmail(email);
        
        if (hospitalOpt.isPresent()) {
            Hospital hospital = hospitalOpt.get();
            if (passwordEncoder.matches(password, hospital.getPassword())) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("message", "Hospital login successful");
                response.put("hospital", hospital);
                response.put("token", "hospital-token-" + hospital.getId());
                return ResponseEntity.ok(response);
            }
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Invalid hospital credentials");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
    
    public ResponseEntity<?> addDoctorToHospital(Long hospitalId, Doctor doctor) {
        Optional<Hospital> hospitalOpt = hospitalRepository.findById(hospitalId);
        
        if (hospitalOpt.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Hospital not found");
            return ResponseEntity.badRequest().body(response);
        }
        
        Hospital hospital = hospitalOpt.get();
        
        // Generate unique doctor ID based on hospital
        String hospitalIdStr = hospital.getHospitalId();
        int doctorNumber = doctorCounters.computeIfAbsent(hospitalIdStr, k -> new AtomicInteger(0)).incrementAndGet();
        String doctorId = hospitalIdStr + "-DOC-" + String.format("%04d", doctorNumber);
        
        doctor.setDoctorId(doctorId);
        doctor.setHospitalEntity(hospital);
        doctor.setHospital(hospital.getName());
        
        // Encode password if provided
        if (doctor.getPassword() != null && !doctor.getPassword().isEmpty()) {
            doctor.setPassword(passwordEncoder.encode(doctor.getPassword()));
        }
        
        Doctor savedDoctor = doctorRepository.save(doctor);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Doctor added successfully");
        response.put("doctorId", doctorId);
        response.put("doctor", savedDoctor);
        return ResponseEntity.ok(response);
    }
    
    public List<Doctor> getDoctorsByHospital(Long hospitalId) {
        return doctorRepository.findByHospitalEntity_Id(hospitalId);
    }
    
    public ResponseEntity<Hospital> getHospitalById(Long id) {
        Optional<Hospital> hospital = hospitalRepository.findById(id);
        return hospital.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }
    
    public List<Hospital> getAllHospitals() {
        return hospitalRepository.findAll();
    }
    
    public ResponseEntity<?> updateHospital(Long id, Hospital hospitalDetails) {
        Optional<Hospital> hospitalOpt = hospitalRepository.findById(id);
        if (hospitalOpt.isPresent()) {
            Hospital hospital = hospitalOpt.get();
            hospital.setName(hospitalDetails.getName());
            hospital.setAddress(hospitalDetails.getAddress());
            hospital.setCity(hospitalDetails.getCity());
            hospital.setState(hospitalDetails.getState());
            hospital.setPhoneNumber(hospitalDetails.getPhoneNumber());
            hospital.setType(hospitalDetails.getType());
            hospital.setBedCount(hospitalDetails.getBedCount());
            hospital.setIcuBeds(hospitalDetails.getIcuBeds());
            hospital.setOperationTheaters(hospitalDetails.getOperationTheaters());
            hospital.setFacilities(hospitalDetails.getFacilities());
            hospital.setSpecialties(hospitalDetails.getSpecialties());
            hospital.setAmbulanceService(hospitalDetails.getAmbulanceService());
            hospital.setBloodBank(hospitalDetails.getBloodBank());
            hospital.setPharmacy24x7(hospitalDetails.getPharmacy24x7());
            hospital.setDiagnosticLab(hospitalDetails.getDiagnosticLab());
            hospital.setEmergencyPhone(hospitalDetails.getEmergencyPhone());
            hospital.setWebsite(hospitalDetails.getWebsite());
            hospital.setLicenseNumber(hospitalDetails.getLicenseNumber());
            hospital.setRegistrationNumber(hospitalDetails.getRegistrationNumber());
            hospital.setYearEstablished(hospitalDetails.getYearEstablished());
            return ResponseEntity.ok(hospitalRepository.save(hospital));
        }
        return ResponseEntity.notFound().build();
    }
}