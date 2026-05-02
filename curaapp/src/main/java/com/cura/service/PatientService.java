package com.cura.service;

import com.cura.model.Patient;
import com.cura.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class PatientService {
    
    @Autowired
    private PatientRepository patientRepository;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }
    
    public ResponseEntity<Patient> getPatientById(Long id) {
        Optional<Patient> patient = patientRepository.findById(id);
        return patient.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    public List<Patient> getPatientsByDoctor(Long doctorId) {
        return patientRepository.findPatientsByDoctor(doctorId);
    }
    
    public List<Patient> getPatientsByCondition(String condition) {
        return patientRepository.findByCondition(condition);
    }
    
    public Patient createPatient(Patient patient) {
        // Encode password if provided
        if (patient.getPassword() != null && !patient.getPassword().isEmpty()) {
            patient.setPassword(passwordEncoder.encode(patient.getPassword()));
        }
        return patientRepository.save(patient);
    }
    
    public ResponseEntity<Patient> updatePatient(Long id, Patient patientDetails) {
        Optional<Patient> patientOpt = patientRepository.findById(id);
        if (patientOpt.isPresent()) {
            Patient patient = patientOpt.get();
            patient.setFullName(patientDetails.getFullName());
            patient.setAge(patientDetails.getAge());
            patient.setGender(patientDetails.getGender());
            patient.setContactNumber(patientDetails.getContactNumber());
            patient.setAddress(patientDetails.getAddress());
            patient.setBloodGroup(patientDetails.getBloodGroup());
            patient.setDiagnosis(patientDetails.getDiagnosis());
            patient.setCondition(patientDetails.getCondition());
            patient.setEmail(patientDetails.getEmail());
            patient.setEmergencyContact(patientDetails.getEmergencyContact());
            patient.setAllergies(patientDetails.getAllergies());
            // Only update password if explicitly provided
            if (patientDetails.getPassword() != null && !patientDetails.getPassword().isEmpty()) {
                patient.setPassword(passwordEncoder.encode(patientDetails.getPassword()));
            }
            return ResponseEntity.ok(patientRepository.save(patient));
        }
        return ResponseEntity.notFound().build();
    }
    
    public ResponseEntity<Void> deletePatient(Long id) {
        if (patientRepository.existsById(id)) {
            patientRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    public List<Patient> searchPatients(String name) {
        return patientRepository.findByFullNameContainingIgnoreCase(name);
    }
}