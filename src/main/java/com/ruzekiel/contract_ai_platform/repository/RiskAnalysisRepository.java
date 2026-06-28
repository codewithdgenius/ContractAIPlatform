package com.ruzekiel.contract_ai_platform.repository;

import com.ruzekiel.contract_ai_platform.entity.RiskAnalysis;
import com.ruzekiel.contract_ai_platform.entity.RiskAnalysis.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository for RiskAnalysis entity
 */
@Repository
public interface RiskAnalysisRepository extends JpaRepository<RiskAnalysis, Long> {
    Optional<RiskAnalysis> findByMortgageId(Long mortgageId);
    List<RiskAnalysis> findByRiskLevel(RiskLevel riskLevel);
    List<RiskAnalysis> findByRecommendedAction(String recommendedAction);
}

