package com.passwordmanager.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class KeysetDTO {
    private Long id;
    private String publicKey;
    private byte[] encryptedPrivateKey;
    private byte[] encryptedMPKey;
    private Boolean isPrimary;
}
