package com.ruzekiel.contract_ai_platform.service;

import com.ruzekiel.contract_ai_platform.entity.RiskAnalysis;
import com.ruzekiel.contract_ai_platform.entity.RiskAnalysis.RiskLevel;
import java.util.Optional;
import java.util.List;

/**
 * Service interface for Risk Analysis
 */
public interface RiskAnalysisService {
    RiskAnalysis performRiskAnalysis(Long mortgageId, Long analyzedByUserId);
    Optional<RiskAnalysis> getRiskAnalysisById(Long id);
    Optional<RiskAnalysis> getRiskAnalysisByMortgageId(Long mortgageId);
    List<RiskAnalysis> getRiskAnalysisByLevel(RiskLevel riskLevel);
    List<RiskAnalysis> getRiskAnalysisByRecommendation(String recommendedAction);
    List<RiskAnalysis> getAllRiskAnalyses();
    RiskAnalysis updateRiskAnalysis(RiskAnalysis riskAnalysis);
    void deleteRiskAnalysis(Long id);
    Double calculateCreditRiskScore(Long borrowerId);
    Double calculateDebtToIncomeRatio(Long borrowerId);
}

