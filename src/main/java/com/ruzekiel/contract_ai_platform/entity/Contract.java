package com.ruzekiel.contract_ai_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Contract entity - represents generated loan contracts
 */
@Entity
@Table(name = "contracts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mortgage_id", nullable = false)
    private Mortgage mortgage;

    @Column(nullable = false, unique = true)
    private String contractNumber;

    @Column(nullable = false)
    private Integer version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractStatus status;  // DRAFT, GENERATED, SIGNED, EXECUTED, CANCELLED

    @Column(columnDefinition = "TEXT", nullable = false)
    private String contractContent;

    @Column(nullable = true)
    private String s3Url;  // AWS S3 URL for contract

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generated_by_user_id", nullable = false)
    private User generatedBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime generatedAt;

    @Column(nullable = true)
    private LocalDateTime signedAt;

    @Column(nullable = true)
    private String borrowerSignature;  // Digital signature or token

    @Column(nullable = true)
    private String lenderSignature;  // Digital signature or token

    @Column(nullable = true)
    private LocalDate effectiveDate;

    @Column(nullable = true)
    private LocalDate expiryDate;

    @Column(nullable = true)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        generatedAt = LocalDateTime.now();
        version = 1;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum ContractStatus {
        DRAFT,
        GENERATED,
        SIGNED,
        EXECUTED,
        CANCELLED
    }
}

