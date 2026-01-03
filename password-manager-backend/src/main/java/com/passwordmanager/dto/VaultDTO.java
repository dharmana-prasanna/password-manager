package com.passwordmanager.dto;

import com.passwordmanager.model.VaultPermission;
import com.passwordmanager.model.VaultType;
import lombok.Builder;
import lombok.Data;
import java.time.Instant;

@Data
@Builder
public class VaultDTO {
    private Long id;
    private String name;
    private VaultType type;
    private byte[] encryptedData;
    private VaultPermission permission;
    private byte[] encryptedVaultKey;
    private Instant modifiedAt;
}
