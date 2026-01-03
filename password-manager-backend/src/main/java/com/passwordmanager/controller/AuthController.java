package com.passwordmanager.controller;

import com.passwordmanager.dto.*;
import com.passwordmanager.model.*;
import com.passwordmanager.service.*;
import com.passwordmanager.service.SRPService.SRPChallenge;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "${app.cors.allowed-origins}")
public class AuthController {
    
    private final UserService userService;
    private final KeysetService keysetService;
    private final VaultService vaultService;
    private final SRPService srpService;
    private final JWTService jwtService;
    private final AuditService auditService;
    
    public AuthController(UserService userService, KeysetService keysetService,
                         VaultService vaultService, SRPService srpService,
                         JWTService jwtService, AuditService auditService) {
        this.userService = userService;
        this.keysetService = keysetService;
        this.vaultService = vaultService;
        this.srpService = srpService;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }
    
    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(
            @RequestBody @Valid RegistrationRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            if (userService.existsByEmail(request.getEmail())) {
                return ResponseEntity
                    .badRequest()
                    .body(new RegistrationResponse("Email already registered"));
            }
            
            User user = User.builder()
                .email(request.getEmail())
                .salt(request.getSalt())
                .verifier(request.getVerifier())
                .createdAt(Instant.now())
                .emailVerified(false)
                .enabled(true)
                .build();
            
            User savedUser = userService.save(user);
            
            Keyset keyset = Keyset.builder()
                .user(savedUser)
                .publicKey(request.getPublicKey())
                .encryptedPrivateKey(request.getEncryptedPrivateKey())
                .encryptedMPKey(new byte[0])  // Will be set by client
                .isPrimary(true)
                .createdAt(Instant.now())
                .build();
            
            keysetService.save(keyset);
            
            Vault vault = Vault.builder()
                .owner(savedUser)
                .name("Personal Vault")
                .type(VaultType.PRIVATE)
                .encryptedData(new byte[0])
                .createdAt(Instant.now())
                .modifiedAt(Instant.now())
                .build();
            
            vaultService.save(vault);
            
            auditService.logSecurityEvent(AuditService.SecurityEvent.builder()
                .type(EventType.USER_REGISTERED)
                .userId(savedUser.getId())
                .ipAddress(httpRequest.getRemoteAddr())
                .success(true)
                .build());
            
            return ResponseEntity.ok(new RegistrationResponse(
                savedUser.getId(),
                "Registration successful"
            ));
            
        } catch (Exception e) {
            auditService.logSecurityEvent(AuditService.SecurityEvent.builder()
                .type(EventType.REGISTRATION_FAILED)
                .ipAddress(httpRequest.getRemoteAddr())
                .details(e.getMessage())
                .success(false)
                .build());
            
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new RegistrationResponse("Registration failed"));
        }
    }
    
    @PostMapping("/login/challenge")
    public ResponseEntity<LoginChallengeResponse> getLoginChallenge(
            @RequestBody @Valid LoginChallengeRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            User user = userService.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
            
            SRPChallenge challenge = srpService.generateChallenge(
                user.getVerifier(),
                user.getSalt()
            );
            
            String sessionId = UUID.randomUUID().toString();
            srpService.storeChallenge(sessionId, challenge, 300);
            
            auditService.logSecurityEvent(AuditService.SecurityEvent.builder()
                .type(EventType.LOGIN_CHALLENGE_ISSUED)
                .userId(user.getId())
                .ipAddress(httpRequest.getRemoteAddr())
                .success(true)
                .build());
            
            return ResponseEntity.ok(new LoginChallengeResponse(
                sessionId,
                user.getSalt(),
                challenge.getServerPublicEphemeral()
            ));
            
        } catch (BadCredentialsException e) {
            auditService.logSecurityEvent(AuditService.SecurityEvent.builder()
                .type(EventType.LOGIN_CHALLENGE_FAILED)
                .ipAddress(httpRequest.getRemoteAddr())
                .details("Invalid email")
                .success(false)
                .build());
            
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new LoginChallengeResponse("Invalid credentials"));
        }
    }
    
    @PostMapping("/login/verify")
    public ResponseEntity<LoginResponse> verifyLogin(
            @RequestBody @Valid LoginVerifyRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            SRPChallenge challenge = srpService.getChallenge(request.getSessionId());
            if (challenge == null) {
                throw new BadCredentialsException("Invalid session");
            }
            
            User user = userService.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
            
            boolean isValid = srpService.verifyClientProof(
                challenge,
                user.getVerifier(),
                request.getClientPublicEphemeral(),
                request.getClientProof()
            );
            
            if (!isValid) {
                auditService.logSecurityEvent(AuditService.SecurityEvent.builder()
                    .type(EventType.LOGIN_FAILED)
                    .userId(user.getId())
                    .ipAddress(httpRequest.getRemoteAddr())
                    .details("Invalid SRP proof")
                    .success(false)
                    .suspicious(true)
                    .build());
                
                return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new LoginResponse("Invalid credentials"));
            }
            
            String serverProof = srpService.generateServerProof(challenge);
            String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
            String refreshToken = jwtService.generateRefreshToken(user.getId());
            
            List<KeysetDTO> keysets = keysetService.findByUserId(user.getId());
            List<VaultDTO> vaults = vaultService.findByUserId(user.getId());
            
            srpService.deleteChallenge(request.getSessionId());
            
            auditService.logSecurityEvent(AuditService.SecurityEvent.builder()
                .type(EventType.LOGIN_SUCCESS)
                .userId(user.getId())
                .ipAddress(httpRequest.getRemoteAddr())
                .userAgent(httpRequest.getHeader("User-Agent"))
                .success(true)
                .build());
            
            ResponseCookie cookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .maxAge(7 * 24 * 60 * 60)
                .path("/api/auth/refresh")
                .build();
            
            return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new LoginResponse(
                    accessToken,
                    serverProof,
                    keysets,
                    vaults,
                    user.getEmail()
                ));
            
        } catch (Exception e) {
            auditService.logSecurityEvent(AuditService.SecurityEvent.builder()
                .type(EventType.LOGIN_FAILED)
                .ipAddress(httpRequest.getRemoteAddr())
                .details(e.getMessage())
                .success(false)
                .build());
            
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new LoginResponse("Authentication failed"));
        }
    }
    
    @PostMapping("/refresh")
    public ResponseEntity<RefreshResponse> refreshToken(
            @CookieValue(name = "refresh_token", required = false) String refreshToken) {
        
        try {
            if (refreshToken == null || !jwtService.validateToken(refreshToken)) {
                throw new BadCredentialsException("Invalid refresh token");
            }
            
            Long userId = jwtService.getUserIdFromToken(refreshToken);
            User user = userService.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("User not found"));
            
            String newAccessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
            
            return ResponseEntity.ok(new RefreshResponse(newAccessToken));
            
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new RefreshResponse(null));
        }
    }
}
