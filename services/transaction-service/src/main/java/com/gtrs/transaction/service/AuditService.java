package com.gtrs.transaction.service;

import com.gtrs.transaction.entity.AuditAction;

import java.util.UUID;

public interface AuditService {

    void logAction(AuditAction action, String entityType, String entityId, String description);

    void logAction(AuditAction action, String entityType, String entityId, String oldValue, String newValue, String description);

    void logUserAction(AuditAction action, String entityType, String entityId, UUID userId, String username, String description);

    void logStatusChange(String entityType, String entityId, String oldStatus, String newStatus, String reason);
}
