package com.passwordmanager.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType eventType;
    
    @Column
    private Long userId;
    
    @Column
    private String ipAddress;
    
    @Column
    private String userAgent;
    
    @Column(nullable = false)
    private Instant timestamp;
    
    @Column(nullable = false)
    private Boolean success;
    
    @Column(nullable = false)
    private Boolean suspicious = false;
    
    @Column(columnDefinition = "TEXT")
    private String details;
}
