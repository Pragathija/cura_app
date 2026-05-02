package com.cura.service;

import com.cura.model.Alert;
import com.cura.repository.AlertRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AlertService {
    
    @Autowired
    private AlertRepository alertRepository;
    
    public List<Alert> getAllAlerts() {
        return alertRepository.findAll();
    }
    
    public List<Alert> getAlertsByPatient(Long patientId) {
        return alertRepository.findByPatientId(patientId);
    }

    public List<Alert> getAlertsByDoctor(Long doctorId) {
        return alertRepository.findByDoctorId(doctorId);
    }
    
    public List<Alert> getActiveAlertsByPatient(Long patientId) {
        return alertRepository.findByPatientIdAndStatus(patientId, "Active");
    }
    
    public List<Alert> getAlertsByStatus(String status) {
        return alertRepository.findByStatus(status);
    }
    
    public ResponseEntity<Alert> getAlertById(Long id) {
        Optional<Alert> alert = alertRepository.findById(id);
        return alert.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    public Alert createAlert(Alert alert) {
        return alertRepository.save(alert);
    }
    
    public ResponseEntity<Alert> updateAlertStatus(Long id, String status) {
        Optional<Alert> alertOpt = alertRepository.findById(id);
        if (alertOpt.isPresent()) {
            Alert alert = alertOpt.get();
            alert.setStatus(status);
            if ("Resolved".equals(status) || "Escalated".equals(status)) {
                alert.setResolvedAt(LocalDateTime.now());
            }
            return ResponseEntity.ok(alertRepository.save(alert));
        }
        return ResponseEntity.notFound().build();
    }
    
    public ResponseEntity<Void> deleteAlert(Long id) {
        if (alertRepository.existsById(id)) {
            alertRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}

