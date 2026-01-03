package com.passwordmanager.service;

import com.passwordmanager.model.*;
import com.passwordmanager.repository.AuditLogRepository;
import lombok.Builder;
import lombok.Data;
import org.springframework.stereotype.Service;
import java.time.Instant;

@Service
public class AuditService {
    
    private final AuditLogRepository auditLogRepository;
    
    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }
    
    public void logSecurityEvent(SecurityEvent event) {
        AuditLog log = AuditLog.builder()
            .eventType(event.getType())
            .userId(event.getUserId())
            .ipAddress(event.getIpAddress())
            .userAgent(event.getUserAgent())
            .timestamp(Instant.now())
            .success(event.getSuccess())
            .suspicious(event.getSuspicious() != null ? event.getSuspicious() : false)
            .details(event.getDetails())
            .build();
        
        auditLogRepository.save(log);
    }
    
    @Data
    @Builder
    public static class SecurityEvent {
        private EventType type;
        private Long userId;
        private String ipAddress;
        private String userAgent;
        private Boolean success;
        private Boolean suspicious;
        private String details;
    }
}
