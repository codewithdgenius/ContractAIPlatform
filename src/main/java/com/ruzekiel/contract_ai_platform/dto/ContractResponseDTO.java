package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for Contract response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractResponseDTO {
    private Long id;
    private Long mortgageId;
    private String contractNumber;
    private Integer version;
    private String status;
    private String s3Url;
    private String generatedBy;
    private LocalDateTime generatedAt;
    private LocalDateTime signedAt;
    private Boolean borrowerSigned;
    private Boolean lenderSigned;
    private LocalDate effectiveDate;
    private LocalDate expiryDate;
}

