package com.cura.controller;

import com.cura.model.Alert;
import com.cura.service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/alerts")
@CrossOrigin(origins = "*")
public class AlertController {
    
    @Autowired
    private AlertService alertService;
    
    @GetMapping
    public List<Alert> getAllAlerts() {
        return alertService.getAllAlerts();
    }
    
    @GetMapping("/patient/{patientId}")
    public List<Alert> getAlertsByPatient(@PathVariable Long patientId) {
        return alertService.getAlertsByPatient(patientId);
    }
    
    @GetMapping("/doctor/{doctorId}")
    public List<Alert> getAlertsByDoctor(@PathVariable Long doctorId) {
        return alertService.getAlertsByDoctor(doctorId);
    }
    
    @GetMapping("/patient/{patientId}/active")
    public List<Alert> getActiveAlertsByPatient(@PathVariable Long patientId) {
        return alertService.getActiveAlertsByPatient(patientId);
    }
    
    @GetMapping("/status/{status}")
    public List<Alert> getAlertsByStatus(@PathVariable String status) {
        return alertService.getAlertsByStatus(status);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Alert> getAlertById(@PathVariable Long id) {
        return alertService.getAlertById(id);
    }
    
    @PostMapping
    public Alert createAlert(@RequestBody Alert alert) {
        return alertService.createAlert(alert);
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<Alert> updateAlertStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate) {
        return alertService.updateAlertStatus(id, statusUpdate.get("status"));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlert(@PathVariable Long id) {
        return alertService.deleteAlert(id);
    }
}

