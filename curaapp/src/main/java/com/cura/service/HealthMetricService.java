package com.cura.service;

import com.cura.model.HealthMetric;
import com.cura.repository.HealthMetricRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HealthMetricService {

    @Autowired
    private HealthMetricRepository healthMetricRepository;

    public List<HealthMetric> getAllMetrics() {
        return healthMetricRepository.findAll();
    }

    public ResponseEntity<HealthMetric> getMetricById(Long id) {
        Optional<HealthMetric> metric = healthMetricRepository.findById(id);
        return metric.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    public List<HealthMetric> getMetricsByPatient(Long patientId) {
        return healthMetricRepository.findByPatientIdOrderByRecordedAtDesc(patientId);
    }

    public ResponseEntity<HealthMetric> getLatestMetricsByPatient(Long patientId) {
        Optional<HealthMetric> metric = healthMetricRepository.findTopByPatientIdOrderByRecordedAtDesc(patientId);
        return metric.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    public HealthMetric createMetric(HealthMetric metric) {
        return healthMetricRepository.save(metric);
    }

    public ResponseEntity<HealthMetric> updateMetric(Long id, HealthMetric metricDetails) {
        Optional<HealthMetric> metricOpt = healthMetricRepository.findById(id);
        if (metricOpt.isPresent()) {
            HealthMetric metric = metricOpt.get();
            metric.setHeartRate(metricDetails.getHeartRate());
            metric.setBloodPressure(metricDetails.getBloodPressure());
            metric.setSpO2(metricDetails.getSpO2());
            metric.setTemperature(metricDetails.getTemperature());
            return ResponseEntity.ok(healthMetricRepository.save(metric));
        }
        return ResponseEntity.notFound().build();
    }

    public ResponseEntity<Void> deleteMetric(Long id) {
        if (healthMetricRepository.existsById(id)) {
            healthMetricRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}

