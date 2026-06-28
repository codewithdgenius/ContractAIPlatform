package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * DTO for Risk Analysis response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskAnalysisResponseDTO {
    private Long id;
    private Long mortgageId;
    private String riskLevel;
    private Double riskScore;
    private Double creditRiskScore;
    private Double debtToIncomeRatio;
    private Double employmentStabilityScore;
    private String riskSummary;
    private String riskFactors;
    private String recommendedAction;
    private String analyzedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

