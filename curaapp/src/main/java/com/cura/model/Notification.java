package com.cura.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long recipientId;
    
    private String recipientRole; // "DOCTOR" or "PATIENT"
    
    private String title;
    
    private String message;
    
    private String type; // "APPOINTMENT", "PRESCRIPTION", "SYSTEM"
    
    private boolean isRead = false;
    
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
