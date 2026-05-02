package com.cura.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "medications")
@Data
public class Medication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    private String dosage;
    
    private String form; // Tablet, Syrup, Injection, Capsule
    
    private String category;
    
    private String manufacturer;
    
    private Double price;
    
    private Integer stockQuantity;
    
    private String description;
    
    private Boolean prescriptionRequired = false;
    
    private String sideEffects;
    
    private String imageUrl;
}