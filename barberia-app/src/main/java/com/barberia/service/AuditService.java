package com.barberia.service;

import com.barberia.entity.AuditLog;
import com.barberia.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(Long barbershopId, Long userId, String action,
                    String resourceType, Long resourceId,
                    String ipAddress, String userAgent,
                    boolean success, String errorMessage) {
        AuditLog log = new AuditLog();
        log.setBarbershopId(barbershopId);
        log.setUserId(userId);
        log.setAction(action);
        log.setResourceType(resourceType);
        log.setResourceId(resourceId);
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setSuccess(success);
        log.setErrorMessage(errorMessage);
        auditLogRepository.save(log);
    }
}
