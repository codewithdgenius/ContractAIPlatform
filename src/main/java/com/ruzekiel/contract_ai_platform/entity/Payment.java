package com.ruzekiel.contract_ai_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Payment entity - tracks loan repayments and schedules
 */
@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mortgage_id", nullable = false)
    private Mortgage mortgage;

    @Column(nullable = false)
    private Integer paymentNumber;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = true)
    private LocalDate paidDate;

    @Column(nullable = false)
    private Double principalAmount;

    @Column(nullable = false)
    private Double interestAmount;

    @Column(nullable = false)
    private Double totalPaymentAmount;

    @Column(nullable = true)
    private Double lateFeeAmount;

    @Column(nullable = true)
    private Double penaltyAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;  // SCHEDULED, PAID, OVERDUE, MISSED

    @Column(nullable = true)
    private String paymentMethod;  // ONLINE, CHECK, BANK_TRANSFER, CASH

    @Column(nullable = true)
    private String transactionReference;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = true)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum PaymentStatus {
        SCHEDULED,
        PAID,
        OVERDUE,
        MISSED
    }
}

