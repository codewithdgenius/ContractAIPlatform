package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.entity.AuditLog;
import com.ruzekiel.contract_ai_platform.entity.AuditLog.AuditAction;
import com.ruzekiel.contract_ai_platform.exception.BusinessException;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.service.AuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/v1/audit-logs")
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AuditLog>> getAuditLogById(@PathVariable Long id) {
        return auditLogService.getAuditLogById(id)
                .map(a -> ResponseEntity.ok(ApiResponse.success(a, "Audit log retrieved")))
                .orElseThrow(() -> new ResourceNotFoundException("Audit log not found: " + id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(
                auditLogService.getAuditLogsByUserId(userId), "Audit logs retrieved"));
    }

    @GetMapping("/action/{action}")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogsByAction(@PathVariable String action) {
        try {
            AuditAction auditAction = AuditAction.valueOf(action.toUpperCase(Locale.ROOT));
            return ResponseEntity.ok(ApiResponse.success(
                    auditLogService.getAuditLogsByAction(auditAction), "Audit logs retrieved"));
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Invalid audit action: " + action, e);
        }
    }

    @GetMapping("/entity")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogsByEntity(
            @RequestParam String entityType, @RequestParam Long entityId) {
        return ResponseEntity.ok(ApiResponse.success(
                auditLogService.getAuditLogsByEntity(entityType, entityId), "Audit logs retrieved"));
    }

    @GetMapping("/range")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return ResponseEntity.ok(ApiResponse.success(
                auditLogService.getAuditLogsByDateRange(startTime, endTime), "Audit logs retrieved"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAllAuditLogs() {
        return ResponseEntity.ok(ApiResponse.success(auditLogService.getAllAuditLogs(), "Audit logs retrieved"));
    }
}
