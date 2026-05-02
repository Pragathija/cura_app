package com.cura.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "hospitals")
@Data
public class Hospital {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String hospitalId;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    private String address;
    
    private String city;
    
    private String state;
    
    private String phoneNumber;
    
    private String licenseNumber;
    
    private String type; // Government, Private, Clinic
    
    private Integer bedCount;
    
    private Boolean isVerified = false;
    
    // Additional hospital bio-data fields
    private String registrationNumber;
    
    private Integer yearEstablished;
    
    private String emergencyPhone;
    
    private Boolean ambulanceService = false;
    
    private Integer icuBeds;
    
    private Integer operationTheaters;
    
    private Boolean bloodBank = false;
    
    private Boolean pharmacy24x7 = false;
    
    private Boolean diagnosticLab = false;
    
    private String ambulancePhone;
    
    private String website;
    
    @Column(columnDefinition = "TEXT")
    private String facilities;
    
    @Column(columnDefinition = "TEXT")
    private String specialties;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}