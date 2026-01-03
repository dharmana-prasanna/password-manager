package com.passwordmanager.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String salt;
    
    @Column(nullable = false, length = 1024)
    private String verifier;  // SRP verifier
    
    @Column(nullable = false)
    private Instant createdAt;
    
    @Column
    private Instant lastLoginAt;
    
    @Column(nullable = false)
    private Boolean emailVerified = false;
    
    @Column(nullable = false)
    private Boolean enabled = true;
}
