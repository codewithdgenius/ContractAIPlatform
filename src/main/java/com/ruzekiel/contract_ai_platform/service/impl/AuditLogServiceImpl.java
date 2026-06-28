package com.ruzekiel.contract_ai_platform.service.impl;

import com.ruzekiel.contract_ai_platform.entity.AuditLog;
import com.ruzekiel.contract_ai_platform.entity.AuditLog.AuditAction;
import com.ruzekiel.contract_ai_platform.entity.User;
import com.ruzekiel.contract_ai_platform.repository.AuditLogRepository;
import com.ruzekiel.contract_ai_platform.repository.UserRepository;
import com.ruzekiel.contract_ai_platform.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service implementation for Audit Logging
 */
@Service
public class AuditLogServiceImpl implements AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public AuditLog logAction(Long userId, AuditAction action, String entityType, Long entityId,
                              String changesDescription, String oldValues, String newValues) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException(
                        "User not found: " + userId));
        AuditLog auditLog = AuditLog.builder()
                .user(user)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .changesDescription(changesDescription)
                .oldValues(oldValues)
                .newValues(newValues)
                .build();
        return auditLogRepository.save(auditLog);
    }

    @Override
    public Optional<AuditLog> getAuditLogById(Long id) {
        return auditLogRepository.findById(id);
    }

    @Override
    public List<AuditLog> getAuditLogsByUserId(Long userId) {
        return auditLogRepository.findByUserIdOrderByTimestampDesc(userId);
    }

    @Override
    public List<AuditLog> getAuditLogsByAction(AuditAction action) {
        return auditLogRepository.findByAction(action);
    }

    @Override
    public List<AuditLog> getAuditLogsByEntity(String entityType, Long entityId) {
        return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId);
    }

    @Override
    public List<AuditLog> getAuditLogsByDateRange(LocalDateTime startTime, LocalDateTime endTime) {
        return auditLogRepository.findByTimestampBetween(startTime, endTime);
    }

    @Override
    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAll();
    }

    @Override
    public void deleteOldAuditLogs(LocalDateTime beforeDate) {
        List<AuditLog> oldLogs = auditLogRepository.findByTimestampBetween(
            LocalDateTime.of(2000, 1, 1, 0, 0), 
            beforeDate
        );
        auditLogRepository.deleteAll(oldLogs);
    }
}

