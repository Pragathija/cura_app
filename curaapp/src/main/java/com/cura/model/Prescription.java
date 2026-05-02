package com.cura.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "prescriptions")
@Data
public class Prescription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;
    
    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;
    
    @ManyToOne
    @JoinColumn(name = "medication_id")
    private Medication medication;
    
    private String dosage;
    
    private String frequency;
    
    private String duration;
    
    private String instructions;
    
    private LocalDateTime prescribedDate;
    
    private LocalDateTime expiryDate;
    
    private Boolean active = true;
    
    @PrePersist
    protected void onCreate() {
        prescribedDate = LocalDateTime.now();
    }
}