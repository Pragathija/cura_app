package com.cura.service;

import com.cura.model.Prescription;
import com.cura.repository.PrescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PrescriptionService {
    
    @Autowired
    private PrescriptionRepository prescriptionRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private com.cura.repository.DoctorRepository doctorRepository;
    
    @Autowired
    private com.cura.repository.MedicationRepository medicationRepository;
    
    public List<Prescription> getAllPrescriptions() {
        return prescriptionRepository.findAll();
    }
    
    public List<Prescription> getPrescriptionsByPatient(Long patientId) {
        return prescriptionRepository.findByPatientId(patientId);
    }
    
    public List<Prescription> getPrescriptionsByDoctor(Long doctorId) {
        return prescriptionRepository.findByDoctorId(doctorId);
    }
    
    public List<Prescription> getActivePrescriptionsByPatient(Long patientId) {
        return prescriptionRepository.findByPatientIdAndActive(patientId, true);
    }
    
    public Prescription createPrescription(Prescription prescription) {
        Prescription saved = prescriptionRepository.save(prescription);
        if (saved.getPatient() != null && saved.getDoctor() != null) {
            String docName = doctorRepository.findById(saved.getDoctor().getId()).map(com.cura.model.Doctor::getName).orElse("Doctor");
            String medName = "Medication";
            if (saved.getMedication() != null) {
                medName = medicationRepository.findById(saved.getMedication().getId()).map(com.cura.model.Medication::getName).orElse("Medication");
            }
            notificationService.createNotification(saved.getPatient().getId(), "PATIENT", "New Prescription", "Dr. " + docName + " prescribed " + medName + ".", "PRESCRIPTION");
        }
        return saved;
    }
    
    public Prescription updatePrescription(Prescription prescription) {
        return prescriptionRepository.save(prescription);
    }
    
    public void deletePrescription(Long id) {
        prescriptionRepository.deleteById(id);
    }
}