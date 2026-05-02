package com.cura.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "doctors")
@Data
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String doctorId;
    
    @Column(nullable = false)
    private String name;
    
    private String specialization;
    
    private String email;
    
    private String phone;
    
    private String hospital;
    
    private String location;
    
    private String qualification;
    
    private Integer experienceYears;
    
    private String password;
    
    private String profileImage;
    
    private Boolean available = true;
    
    @ManyToOne
    @JoinColumn(name = "hospital_id")
    private Hospital hospitalEntity;
}