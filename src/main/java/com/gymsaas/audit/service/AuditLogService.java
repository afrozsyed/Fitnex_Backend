package com.gymsaas.audit.service;

import com.gymsaas.audit.entity.AuditLog;
import com.gymsaas.audit.enums.AuditAction;
import com.gymsaas.audit.repository.AuditLogRepository;
import com.gymsaas.common.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

/**
 * Audit log service — logs significant actions asynchronously.
 * Uses REQUIRES_NEW to ensure audit logs are persisted even if
 * the parent transaction fails.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(AuditAction action,
                    String entityType,
                    UUID entityId,
                    Map<String, Object> oldValue,
                    Map<String, Object> newValue) {
        try {
            String gymIdStr = TenantContext.getCurrentGymId();
            String userIdStr = TenantContext.getCurrentUserId();

            AuditLog auditLog = AuditLog.builder()
                    .gymId(gymIdStr != null ? UUID.fromString(gymIdStr) : null)
                    .userId(userIdStr != null ? UUID.fromString(userIdStr) : null)
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .oldValue(oldValue)
                    .newValue(newValue)
                    .requestId(MDC.get("requestId"))
                    .build();

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to save audit log: {}", e.getMessage(), e);
        }
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSimple(AuditAction action, String entityType, UUID entityId) {
        log(action, entityType, entityId, null, null);
    }
}
