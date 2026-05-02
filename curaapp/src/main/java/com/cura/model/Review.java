package com.cura.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
@Data
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;
    
    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;
    
    private Integer rating; // 1-5
    
    @Column(length = 1000)
    private String comment;
    
    private LocalDateTime reviewDate;
    
    @PrePersist
    protected void onCreate() {
        reviewDate = LocalDateTime.now();
    }
}