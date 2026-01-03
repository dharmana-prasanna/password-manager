package com.passwordmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String accessToken;
    private String serverProof;
    private List<KeysetDTO> keysets;
    private List<VaultDTO> vaults;
    private String email;
    
    public LoginResponse(String message) {
        this.accessToken = null;
        this.serverProof = message;
        this.keysets = null;
        this.vaults = null;
        this.email = null;
    }
}
