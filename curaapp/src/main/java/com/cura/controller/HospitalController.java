package com.cura.controller;

import com.cura.model.Doctor;
import com.cura.model.Hospital;
import com.cura.service.HospitalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/hospitals")
@CrossOrigin(origins = "*")
public class HospitalController {
    
    @Autowired
    private HospitalService hospitalService;
    
    @PostMapping("/register")
    public ResponseEntity<?> registerHospital(@RequestBody Hospital hospital) {
        return hospitalService.registerHospital(hospital);
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> loginHospital(@RequestBody Map<String, String> credentials) {
        return hospitalService.loginHospital(
            credentials.get("email"), 
            credentials.get("password")
        );
    }
    
    @PostMapping("/{hospitalId}/doctors")
    public ResponseEntity<?> addDoctorToHospital(
            @PathVariable Long hospitalId,
            @RequestBody Doctor doctor) {
        return hospitalService.addDoctorToHospital(hospitalId, doctor);
    }
    
    @GetMapping("/{hospitalId}/doctors")
    public List<Doctor> getDoctorsByHospital(@PathVariable Long hospitalId) {
        return hospitalService.getDoctorsByHospital(hospitalId);
    }
    
    @GetMapping
    public List<Hospital> getAllHospitals() {
        return hospitalService.getAllHospitals();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Hospital> getHospitalById(@PathVariable Long id) {
        return hospitalService.getHospitalById(id);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateHospital(
            @PathVariable Long id, 
            @RequestBody Hospital hospital) {
        return hospitalService.updateHospital(id, hospital);
    }
}