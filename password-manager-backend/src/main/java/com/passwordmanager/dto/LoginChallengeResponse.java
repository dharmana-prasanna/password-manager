package com.passwordmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginChallengeResponse {
    private String sessionId;
    private String salt;
    private String serverPublicEphemeral;
    
    public LoginChallengeResponse(String message) {
        this.sessionId = null;
        this.salt = null;
        this.serverPublicEphemeral = message;
    }
}
