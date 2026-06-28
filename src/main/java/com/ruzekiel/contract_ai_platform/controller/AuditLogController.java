package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.entity.AuditLog;
import com.ruzekiel.contract_ai_platform.entity.AuditLog.AuditAction;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for Audit Logging
 */
@RestController
@RequestMapping("/api/v1/audit-logs")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AuditLog>> getAuditLogById(@PathVariable Long id) {
        Optional<AuditLog> auditLog = auditLogService.getAuditLogById(id);
        if (!auditLog.isPresent()) {
            throw new ResourceNotFoundException("Audit log not found: " + id);
        }
        return ResponseEntity.ok(ApiResponse.success(auditLog.get(), "Audit log retrieved"));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogsByUser(@PathVariable Long userId) {
        List<AuditLog> auditLogs = auditLogService.getAuditLogsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(auditLogs, "Audit logs retrieved"));
    }

    @GetMapping("/action/{action}")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogsByAction(@PathVariable String action) {
        try {
            AuditAction auditAction = AuditAction.valueOf(action.toUpperCase());
            List<AuditLog> auditLogs = auditLogService.getAuditLogsByAction(auditAction);
            return ResponseEntity.ok(ApiResponse.success(auditLogs, "Audit logs retrieved"));
        } catch (IllegalArgumentException e) {
            throw new ResourceNotFoundException("Invalid audit action: " + action);
        }
    }

    @GetMapping("/entity")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogsByEntity(
            @RequestParam String entityType, @RequestParam Long entityId) {
        List<AuditLog> auditLogs = auditLogService.getAuditLogsByEntity(entityType, entityId);
        return ResponseEntity.ok(ApiResponse.success(auditLogs, "Audit logs retrieved"));
    }

    @GetMapping("/range")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<AuditLog> auditLogs = auditLogService.getAuditLogsByDateRange(startTime, endTime);
        return ResponseEntity.ok(ApiResponse.success(auditLogs, "Audit logs retrieved"));
    }

    @GetMapping()
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAllAuditLogs() {
        List<AuditLog> auditLogs = auditLogService.getAllAuditLogs();
        return ResponseEntity.ok(ApiResponse.success(auditLogs, "All audit logs retrieved"));
    }
}

