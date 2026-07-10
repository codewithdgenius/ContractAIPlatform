package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractRiskAnalysisDTO {
    private String overallRiskLevel;
    private Double riskScore;
    private List<ClauseRisk> clauseRisks;
    private List<String> riskFactors;
    private String recommendation;
}
