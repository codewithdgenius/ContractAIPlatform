package com.ruzekiel.contract_ai_platform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Document entity - manages all uploaded files
 */
@Entity
@Table(name = "documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mortgage_id", nullable = false)
    private Mortgage mortgage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrower_id", nullable = false)
    private Borrower borrower;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String fileType;  // PDF, DOCX, JPG, PNG

    @Column(nullable = false)
    private String documentType;  // ID_PROOF, INCOME_PROOF, PROPERTY_DOCS, BANK_STATEMENTS, etc.

    @Column(nullable = false)
    private Long fileSize;  // in bytes

    @Column(nullable = true)
    private String s3Url;  // AWS S3 URL

    @Column(nullable = true)
    private String localFilePath;  // Local storage path

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by_user_id", nullable = false)
    private User uploadedBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime uploadedAt;

    @Column(nullable = false)
    private Boolean isVerified;

    @Column(nullable = true)
    private LocalDateTime verifiedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_user_id", nullable = true)
    private User verifiedBy;

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
        isVerified = false;
    }
}

