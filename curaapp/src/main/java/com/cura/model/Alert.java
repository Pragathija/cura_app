package com.cura.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
@Data
public class Alert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;
    
    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;
    
    private String alertType; // Fall Detected, Low SpO2, High Heart Rate, Review Submitted, etc.
    
    private String status; // Active, Escalated, Resolved
    
    private String severity; // Low, Medium, High, Critical
    
    private String description;
    
    private LocalDateTime triggeredAt;
    
    private LocalDateTime resolvedAt;
    
    @PrePersist
    protected void onCreate() {
        triggeredAt = LocalDateTime.now();
    }
}