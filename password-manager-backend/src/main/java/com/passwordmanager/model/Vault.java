package com.passwordmanager.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "vaults")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vault {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
    
    @Column(nullable = false)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VaultType type;
    
    @Column(nullable = false, columnDefinition = "BYTEA")
    private byte[] encryptedData;  // Encrypted vault contents
    
    @Column(nullable = false)
    private Instant createdAt;
    
    @Column(nullable = false)
    private Instant modifiedAt;
}
