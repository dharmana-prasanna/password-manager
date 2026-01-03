package com.passwordmanager.service;

import com.passwordmanager.dto.VaultDTO;
import com.passwordmanager.model.*;
import com.passwordmanager.repository.*;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VaultService {
    
    private final VaultRepository vaultRepository;
    private final VaultAccessRepository vaultAccessRepository;
    
    public VaultService(VaultRepository vaultRepository, 
                       VaultAccessRepository vaultAccessRepository) {
        this.vaultRepository = vaultRepository;
        this.vaultAccessRepository = vaultAccessRepository;
    }
    
    public Vault save(Vault vault) {
        return vaultRepository.save(vault);
    }
    
    public List<VaultDTO> findByUserId(Long userId) {
        // Get vaults owned by user
        List<Vault> ownedVaults = vaultRepository.findByOwnerId(userId);
        
        // Get vaults shared with user
        List<VaultAccess> sharedAccess = vaultAccessRepository.findByUserIdAndRevokedAtIsNull(userId);
        
        List<VaultDTO> result = ownedVaults.stream()
            .map(vault -> toDTO(vault, VaultPermission.OWNER, null))
            .collect(Collectors.toList());
        
        result.addAll(sharedAccess.stream()
            .map(access -> toDTO(access.getVault(), access.getPermission(), access.getEncryptedVaultKey()))
            .collect(Collectors.toList()));
        
        return result;
    }
    
    private VaultDTO toDTO(Vault vault, VaultPermission permission, byte[] encryptedVaultKey) {
        return VaultDTO.builder()
            .id(vault.getId())
            .name(vault.getName())
            .type(vault.getType())
            .encryptedData(vault.getEncryptedData())
            .permission(permission)
            .encryptedVaultKey(encryptedVaultKey)
            .modifiedAt(vault.getModifiedAt())
            .build();
    }
}
