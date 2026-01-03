package com.passwordmanager.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "keysets")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Keyset {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String publicKey;  // RSA public key (JWK format)
    
    @Column(nullable = false, columnDefinition = "BYTEA")
    private byte[] encryptedPrivateKey;  // RSA private key encrypted with MP Key
    
    @Column(nullable = false, columnDefinition = "BYTEA")
    private byte[] encryptedMPKey;  // MP Key encrypted with MUK
    
    @Column(nullable = false)
    private Boolean isPrimary = false;
    
    @Column(nullable = false)
    private Instant createdAt;
    
    @Column
    private Instant revokedAt;
}
