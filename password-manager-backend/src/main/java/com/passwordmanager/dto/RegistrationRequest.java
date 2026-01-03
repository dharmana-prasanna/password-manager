package com.passwordmanager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegistrationRequest {
    @NotBlank
    @Email
    private String email;
    
    @NotBlank
    private String salt;
    
    @NotBlank
    private String verifier;
    
    @NotBlank
    private String publicKey;
    
    private byte[] encryptedPrivateKey;
}
