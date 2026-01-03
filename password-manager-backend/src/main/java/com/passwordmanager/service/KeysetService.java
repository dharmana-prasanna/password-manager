package com.passwordmanager.service;

import com.passwordmanager.dto.KeysetDTO;
import com.passwordmanager.model.Keyset;
import com.passwordmanager.repository.KeysetRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class KeysetService {
    
    private final KeysetRepository keysetRepository;
    
    public KeysetService(KeysetRepository keysetRepository) {
        this.keysetRepository = keysetRepository;
    }
    
    public Keyset save(Keyset keyset) {
        return keysetRepository.save(keyset);
    }
    
    public List<KeysetDTO> findByUserId(Long userId) {
        return keysetRepository.findByUserId(userId).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }
    
    private KeysetDTO toDTO(Keyset keyset) {
        return KeysetDTO.builder()
            .id(keyset.getId())
            .publicKey(keyset.getPublicKey())
            .encryptedPrivateKey(keyset.getEncryptedPrivateKey())
            .encryptedMPKey(keyset.getEncryptedMPKey())
            .isPrimary(keyset.getIsPrimary())
            .build();
    }
}
