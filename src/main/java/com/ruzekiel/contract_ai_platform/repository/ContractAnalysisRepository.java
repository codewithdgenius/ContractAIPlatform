package com.ruzekiel.contract_ai_platform.repository;

import com.ruzekiel.contract_ai_platform.entity.ContractAnalysis;
import com.ruzekiel.contract_ai_platform.entity.ContractAnalysis.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContractAnalysisRepository extends JpaRepository<ContractAnalysis, Long> {
    Optional<ContractAnalysis> findByContractId(Long contractId);
    List<ContractAnalysis> findByOverallRiskLevel(RiskLevel riskLevel);
    List<ContractAnalysis> findByRiskScoreGreaterThan(Double threshold);
    List<ContractAnalysis> findByAnalysisCompleted(Boolean completed);
}
