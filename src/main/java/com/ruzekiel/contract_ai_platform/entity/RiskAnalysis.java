package com.ruzekiel.contract_ai_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * RiskAnalysis entity - AI-driven risk scoring and evaluation
 */
@Entity
@Table(name = "risk_analyses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mortgage_id", nullable = false)
    private Mortgage mortgage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiskLevel riskLevel;  // LOW, MEDIUM, HIGH

    @Column(nullable = false)
    private Double riskScore;  // 0.0 to 100.0

    @Column(nullable = false)
    private Double creditRiskScore;

    @Column(nullable = false)
    private Double debtToIncomeRatio;

    @Column(nullable = false)
    private Double employmentStabilityScore;

    @Column(columnDefinition = "TEXT", nullable = true)
    private String riskSummary;

    @Column(columnDefinition = "TEXT", nullable = true)
    private String riskFactors;  // JSON or comma-separated

    @Column(nullable = true)
    private String recommendedAction;  // APPROVE, REJECT, MANUAL_REVIEW

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analyzed_by_user_id", nullable = true)
    private User analyzedBy;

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

    public enum RiskLevel {
        LOW,
        MEDIUM,
        HIGH
    }
}

