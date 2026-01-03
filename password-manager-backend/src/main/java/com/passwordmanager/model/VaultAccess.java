package com.passwordmanager.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "vault_access")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VaultAccess {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vault_id", nullable = false)
    private Vault vault;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false, columnDefinition = "BYTEA")
    private byte[] encryptedVaultKey;  // Vault key encrypted with user's RSA public key
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VaultPermission permission;
    
    @Column(nullable = false)
    private Instant grantedAt;
    
    @Column
    private Instant revokedAt;
}
