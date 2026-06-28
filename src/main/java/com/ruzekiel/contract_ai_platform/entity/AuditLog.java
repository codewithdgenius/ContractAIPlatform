package com.ruzekiel.contract_ai_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * AuditLog entity - tracks all system actions for compliance
 */
@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditAction action;  // CREATE, UPDATE, DELETE, APPROVE, REJECT, UPLOAD, DOWNLOAD, etc.

    @Column(nullable = false)
    private String entityType;  // e.g., "Mortgage", "Document", "Borrower"

    @Column(nullable = false)
    private Long entityId;

    @Column(columnDefinition = "TEXT", nullable = true)
    private String changesDescription;  // What changed (JSON format)

    @Column(columnDefinition = "TEXT", nullable = true)
    private String oldValues;  // Previous values (JSON format)

    @Column(columnDefinition = "TEXT", nullable = true)
    private String newValues;  // New values (JSON format)

    @Column(nullable = true)
    private String ipAddress;

    @Column(nullable = true)
    private String userAgent;

    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }

    public enum AuditAction {
        CREATE,
        UPDATE,
        DELETE,
        APPROVE,
        REJECT,
        UPLOAD,
        DOWNLOAD,
        VIEW,
        SIGN,
        APPROVE_DOCUMENT,
        REJECT_DOCUMENT
    }
}

