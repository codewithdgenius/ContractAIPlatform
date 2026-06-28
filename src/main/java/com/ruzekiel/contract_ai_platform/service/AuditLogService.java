package com.ruzekiel.contract_ai_platform.service;

import com.ruzekiel.contract_ai_platform.entity.AuditLog;
import com.ruzekiel.contract_ai_platform.entity.AuditLog.AuditAction;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Audit Logging
 */
public interface AuditLogService {
    AuditLog logAction(Long userId, AuditAction action, String entityType, Long entityId, 
                       String changesDescription, String oldValues, String newValues);
    Optional<AuditLog> getAuditLogById(Long id);
    List<AuditLog> getAuditLogsByUserId(Long userId);
    List<AuditLog> getAuditLogsByAction(AuditAction action);
    List<AuditLog> getAuditLogsByEntity(String entityType, Long entityId);
    List<AuditLog> getAuditLogsByDateRange(LocalDateTime startTime, LocalDateTime endTime);
    List<AuditLog> getAllAuditLogs();
    void deleteOldAuditLogs(LocalDateTime beforeDate);
}

