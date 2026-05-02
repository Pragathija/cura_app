package com.cura.controller;

import com.cura.model.Medication;
import com.cura.service.MedicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/medications")
@CrossOrigin(origins = "*")
public class MedicationController {
    
    @Autowired
    private MedicationService medicationService;
    
    @GetMapping
    public List<Medication> getAllMedications() {
        return medicationService.getAllMedications();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Medication> getMedicationById(@PathVariable Long id) {
        return medicationService.getMedicationById(id);
    }
    
    @GetMapping("/category/{category}")
    public List<Medication> getMedicationsByCategory(@PathVariable String category) {
        return medicationService.getMedicationsByCategory(category);
    }
    
    @PostMapping
    public Medication createMedication(@RequestBody Medication medication) {
        return medicationService.createMedication(medication);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Medication> updateMedication(@PathVariable Long id, @RequestBody Medication medication) {
        return medicationService.updateMedication(id, medication);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMedication(@PathVariable Long id) {
        return medicationService.deleteMedication(id);
    }
}