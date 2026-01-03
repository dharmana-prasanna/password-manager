package com.passwordmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegistrationResponse {
    private Long userId;
    private String message;
    
    public RegistrationResponse(String message) {
        this.message = message;
    }
}
