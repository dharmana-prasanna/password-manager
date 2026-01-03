package com.passwordmanager.repository;

import com.passwordmanager.model.VaultAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface VaultAccessRepository extends JpaRepository<VaultAccess, Long> {
    List<VaultAccess> findByUserIdAndRevokedAtIsNull(Long userId);
    Optional<VaultAccess> findByVaultIdAndUserIdAndRevokedAtIsNull(Long vaultId, Long userId);
}
