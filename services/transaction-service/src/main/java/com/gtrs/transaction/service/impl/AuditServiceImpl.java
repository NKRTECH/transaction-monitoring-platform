package com.gtrs.transaction.service.impl;

import com.gtrs.transaction.entity.AuditAction;
import com.gtrs.transaction.entity.AuditLog;
import com.gtrs.transaction.repository.AuditLogRepository;
import com.gtrs.transaction.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAction(AuditAction action, String entityType, String entityId, String description) {
        logAction(action, entityType, entityId, null, null, description);
    }

    @Override
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logAction(AuditAction action, String entityType, String entityId, 
                          String oldValue, String newValue, String description) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .oldValue(oldValue)
                    .newValue(newValue)
                    .description(description)
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Audit log created: {} on {} {}", action, entityType, entityId);
        } catch (Exception e) {
            log.error("Failed to create audit log for {} on {} {}", action, entityType, entityId, e);
        }
    }

    @Override
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logUserAction(AuditAction action, String entityType, String entityId,
                              UUID userId, String username, String description) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .action(action)
                    .entityType(entityType)
                    .entityId(entityId)
                    .userId(userId)
                    .username(username)
                    .description(description)
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("User audit log created: {} by {} on {} {}", action, username, entityType, entityId);
        } catch (Exception e) {
            log.error("Failed to create user audit log", e);
        }
    }

    @Override
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logStatusChange(String entityType, String entityId, String oldStatus, 
                                String newStatus, String reason) {
        try {
            String description = String.format("Status changed from %s to %s", oldStatus, newStatus);
            if (reason != null && !reason.isBlank()) {
                description += ". Reason: " + reason;
            }

            AuditLog auditLog = AuditLog.builder()
                    .action(AuditAction.STATUS_CHANGE)
                    .entityType(entityType)
                    .entityId(entityId)
                    .oldValue(oldStatus)
                    .newValue(newStatus)
                    .description(description)
                    .build();

            auditLogRepository.save(auditLog);
            log.debug("Status change audit log created for {} {}", entityType, entityId);
        } catch (Exception e) {
            log.error("Failed to create status change audit log", e);
        }
    }
}
