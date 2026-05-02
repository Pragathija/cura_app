package com.cura.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "patients")
@Data
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String patientId; // Auto-generated patient ID for login
    
    @Column(nullable = false)
    private String fullName;
    
    private Integer age;
    
    private String gender;
    
    @Column(unique = true)
    private String contactNumber;
    
    private String address;
    
    private String bloodGroup;
    
    private String diagnosis;
    
    @Column(name = "conditions")
    private String condition; // Stable, Critical, Moderate
    
    private LocalDate lastVisit;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    private String emergencyContact;
    
    private String allergies;
    
    private String currentMedications;
    
    @ManyToOne
    @JoinColumn(name = "primary_doctor_id")
    private Doctor primaryDoctor;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}