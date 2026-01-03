package com.passwordmanager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginChallengeRequest {
    @NotBlank
    @Email
    private String email;
}
