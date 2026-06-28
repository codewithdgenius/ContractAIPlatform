package com.ruzekiel.contract_ai_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Mortgage entity - represents the loan product and application
 */
@Entity
@Table(name = "mortgages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mortgage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String loanNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrower_id", nullable = false)
    private Borrower borrower;

    @Column(nullable = false)
    private String propertyAddress;

    @Column(nullable = false)
    private String propertyCity;

    @Column(nullable = false)
    private String propertyState;

    @Column(nullable = false)
    private String propertyZipCode;

    @Column(nullable = false)
    private Double propertyValue;

    @Column(nullable = false)
    private Double loanAmount;

    @Column(nullable = false)
    private Double downPaymentAmount;

    @Column(nullable = false)
    private Double interestRate;

    @Column(nullable = false)
    private Integer loanTermMonths;

    @Column(nullable = false)
    private String loanType;  // FIXED, VARIABLE, HYBRID

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MortgageStatus status;  // PENDING, APPROVED, REJECTED, CLOSED

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = true)
    private LocalDateTime approvedAt;

    @Column(nullable = true)
    private LocalDateTime closedAt;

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

    public enum MortgageStatus {
        PENDING,
        APPROVED,
        REJECTED,
        CLOSED
    }
}

