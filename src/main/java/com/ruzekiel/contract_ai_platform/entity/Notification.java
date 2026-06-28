package com.ruzekiel.contract_ai_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Notification entity - manages email and system alerts
 */
@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User recipient;

    @Column(nullable = false)
    private String subject;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Column(nullable = false)
    private String notificationType;  // EMAIL, SMS, IN_APP, PUSH

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status;  // PENDING, SENT, FAILED, READ

    @Column(nullable = true)
    private String recipientEmail;

    @Column(nullable = true)
    private String recipientPhone;

    @Column(nullable = true)
    private Integer retryAttempts;

    @Column(nullable = true)
    private String failureReason;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = true)
    private LocalDateTime sentAt;

    @Column(nullable = true)
    private LocalDateTime readAt;

    @Column(nullable = true)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        retryAttempts = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum NotificationStatus {
        PENDING,
        SENT,
        FAILED,
        READ
    }
}

