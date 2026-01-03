package com.passwordmanager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginVerifyRequest {
    @NotBlank
    private String sessionId;
    
    @NotBlank
    @Email
    private String email;
    
    @NotBlank
    private String clientPublicEphemeral;
    
    @NotBlank
    private String clientProof;
}
