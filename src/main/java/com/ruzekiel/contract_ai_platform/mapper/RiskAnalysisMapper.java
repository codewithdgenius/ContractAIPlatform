package com.ruzekiel.contract_ai_platform.mapper;

import com.ruzekiel.contract_ai_platform.dto.RiskAnalysisResponseDTO;
import com.ruzekiel.contract_ai_platform.entity.RiskAnalysis;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between RiskAnalysis and RiskAnalysisResponseDTO
 */
@Component
public class RiskAnalysisMapper {

    public RiskAnalysisResponseDTO toRiskAnalysisResponseDTO(RiskAnalysis riskAnalysis) {
        if (riskAnalysis == null) {
            return null;
        }
        return RiskAnalysisResponseDTO.builder()
                .id(riskAnalysis.getId())
                .mortgageId(riskAnalysis.getMortgage().getId())
                .riskLevel(riskAnalysis.getRiskLevel().toString())
                .riskScore(riskAnalysis.getRiskScore())
                .creditRiskScore(riskAnalysis.getCreditRiskScore())
                .debtToIncomeRatio(riskAnalysis.getDebtToIncomeRatio())
                .employmentStabilityScore(riskAnalysis.getEmploymentStabilityScore())
                .riskSummary(riskAnalysis.getRiskSummary())
                .riskFactors(riskAnalysis.getRiskFactors())
                .recommendedAction(riskAnalysis.getRecommendedAction())
                .analyzedBy(riskAnalysis.getAnalyzedBy() != null ? riskAnalysis.getAnalyzedBy().getEmail() : null)
                .createdAt(riskAnalysis.getCreatedAt())
                .updatedAt(riskAnalysis.getUpdatedAt())
                .build();
    }
}

