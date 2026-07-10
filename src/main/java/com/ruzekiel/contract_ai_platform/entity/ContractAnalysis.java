package com.ruzekiel.contract_ai_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "contract_analyses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false, unique = true)
    private Contract contract;

    // Ingestion Intelligence - Contract Profile
    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String parties;

    @Column(columnDefinition = "TEXT")
    private String obligations;

    @Column(columnDefinition = "TEXT")
    private String financialTerms;

    @Column(columnDefinition = "TEXT")
    private String terminationRules;

    @Column(columnDefinition = "TEXT")
    private String importantDates;

    // Risk Analysis
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiskLevel overallRiskLevel;

    @Column(nullable = false)
    private Double riskScore; // 0-100

    @Column(columnDefinition = "TEXT")
    private String riskFactors; // JSON array of risk details

    @Column(columnDefinition = "TEXT")
    private String clauseRisks; // JSON array of clause-level risks

    // Structured Data Extraction
    private LocalDate contractStartDate;

    private LocalDate contractEndDate;

    @Column(length = 100)
    private String renewalType;

    private Double paymentAmount;

    @Column(length = 10)
    private String currency;

    private Integer terminationNoticePeriodDays;

    @Column(length = 200)
    private String jurisdiction;

    @Column(length = 200)
    private String governingLaw;

    // Vector embeddings for retrieval
    @Column(columnDefinition = "TEXT")
    private String contractChunks; // JSON array of text chunks

    @Column(columnDefinition = "TEXT")
    private String chunkEmbeddings; // JSON array of embeddings (stored as base64 or serialized)

    // Metadata
    @Column(nullable = false)
    private Boolean analysisCompleted;

    @Column(nullable = false, updatable = false)
    private LocalDateTime analyzedAt;

    @Column(nullable = true)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        analyzedAt = LocalDateTime.now();
        analysisCompleted = false;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum RiskLevel {
        LOW,
        MEDIUM,
        HIGH,
        CRITICAL
    }
}
