package com.cura.controller;

import com.cura.model.HealthMetric;
import com.cura.service.HealthMetricService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/health-metrics")
@CrossOrigin(origins = "*")
public class HealthMetricController {

    @Autowired
    private HealthMetricService healthMetricService;

    @GetMapping
    public List<HealthMetric> getAllMetrics() {
        return healthMetricService.getAllMetrics();
    }

    @GetMapping("/{id}")
    public ResponseEntity<HealthMetric> getMetricById(@PathVariable Long id) {
        return healthMetricService.getMetricById(id);
    }

    @GetMapping("/patient/{patientId}")
    public List<HealthMetric> getMetricsByPatient(@PathVariable Long patientId) {
        return healthMetricService.getMetricsByPatient(patientId);
    }

    @GetMapping("/patient/{patientId}/latest")
    public ResponseEntity<HealthMetric> getLatestMetricsByPatient(@PathVariable Long patientId) {
        return healthMetricService.getLatestMetricsByPatient(patientId);
    }

    @PostMapping
    public HealthMetric createMetric(@RequestBody HealthMetric metric) {
        return healthMetricService.createMetric(metric);
    }

    @PutMapping("/{id}")
    public ResponseEntity<HealthMetric> updateMetric(@PathVariable Long id, @RequestBody HealthMetric metric) {
        return healthMetricService.updateMetric(id, metric);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMetric(@PathVariable Long id) {
        return healthMetricService.deleteMetric(id);
    }
}

