package com.cura.service;

import com.cura.model.Medication;
import com.cura.repository.MedicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class MedicationService {
    
    @Autowired
    private MedicationRepository medicationRepository;
    
    public List<Medication> getAllMedications() {
        return medicationRepository.findAll();
    }
    
    public ResponseEntity<Medication> getMedicationById(Long id) {
        Optional<Medication> medication = medicationRepository.findById(id);
        return medication.map(ResponseEntity::ok)
                        .orElse(ResponseEntity.notFound().build());
    }
    
    public List<Medication> getMedicationsByCategory(String category) {
        return medicationRepository.findByCategory(category);
    }
    
    public Medication createMedication(Medication medication) {
        return medicationRepository.save(medication);
    }
    
    public ResponseEntity<Medication> updateMedication(Long id, Medication medicationDetails) {
        Optional<Medication> medicationOpt = medicationRepository.findById(id);
        if (medicationOpt.isPresent()) {
            Medication medication = medicationOpt.get();
            medication.setName(medicationDetails.getName());
            medication.setDosage(medicationDetails.getDosage());
            medication.setForm(medicationDetails.getForm());
            medication.setCategory(medicationDetails.getCategory());
            medication.setPrice(medicationDetails.getPrice());
            medication.setStockQuantity(medicationDetails.getStockQuantity());
            return ResponseEntity.ok(medicationRepository.save(medication));
        }
        return ResponseEntity.notFound().build();
    }
    
    public ResponseEntity<Void> deleteMedication(Long id) {
        if (medicationRepository.existsById(id)) {
            medicationRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}