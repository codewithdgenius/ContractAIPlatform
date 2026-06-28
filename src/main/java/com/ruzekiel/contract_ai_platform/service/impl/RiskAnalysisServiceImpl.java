package com.ruzekiel.contract_ai_platform.service.impl;

import com.ruzekiel.contract_ai_platform.entity.RiskAnalysis;
import com.ruzekiel.contract_ai_platform.entity.RiskAnalysis.RiskLevel;
import com.ruzekiel.contract_ai_platform.entity.Borrower;
import com.ruzekiel.contract_ai_platform.entity.Mortgage;
import com.ruzekiel.contract_ai_platform.entity.User;
import com.ruzekiel.contract_ai_platform.repository.RiskAnalysisRepository;
import com.ruzekiel.contract_ai_platform.repository.BorrowerRepository;
import com.ruzekiel.contract_ai_platform.repository.MortgageRepository;
import com.ruzekiel.contract_ai_platform.repository.UserRepository;
import com.ruzekiel.contract_ai_platform.service.RiskAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

/**
 * Service implementation for Risk Analysis
 */
@Service
public class RiskAnalysisServiceImpl implements RiskAnalysisService {

    @Autowired
    private RiskAnalysisRepository riskAnalysisRepository;

    @Autowired
    private MortgageRepository mortgageRepository;

    @Autowired
    private BorrowerRepository borrowerRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public RiskAnalysis performRiskAnalysis(Long mortgageId, Long analyzedByUserId) {
        Optional<Mortgage> mortgage = mortgageRepository.findById(mortgageId);
        Optional<User> user = userRepository.findById(analyzedByUserId);
        
        if (mortgage.isPresent() && user.isPresent()) {
            Borrower borrower = mortgage.get().getBorrower();
            
            Double creditRiskScore = calculateCreditRiskScore(borrower.getId());
            Double debtToIncomeRatio = calculateDebtToIncomeRatio(borrower.getId());
            Double employmentStabilityScore = calculateEmploymentStabilityScore(borrower);
            
            Double riskScore = (creditRiskScore * 0.4) + (debtToIncomeRatio * 0.4) + (employmentStabilityScore * 0.2);
            RiskLevel riskLevel = determineRiskLevel(riskScore);
            
            RiskAnalysis riskAnalysis = RiskAnalysis.builder()
                    .mortgage(mortgage.get())
                    .riskScore(riskScore)
                    .creditRiskScore(creditRiskScore)
                    .debtToIncomeRatio(debtToIncomeRatio)
                    .employmentStabilityScore(employmentStabilityScore)
                    .riskLevel(riskLevel)
                    .recommendedAction(getRecommendedAction(riskLevel))
                    .analyzedBy(user.get())
                    .build();
            
            return riskAnalysisRepository.save(riskAnalysis);
        }
        return null;
    }

    @Override
    public Optional<RiskAnalysis> getRiskAnalysisById(Long id) {
        return riskAnalysisRepository.findById(id);
    }

    @Override
    public Optional<RiskAnalysis> getRiskAnalysisByMortgageId(Long mortgageId) {
        return riskAnalysisRepository.findByMortgageId(mortgageId);
    }

    @Override
    public List<RiskAnalysis> getRiskAnalysisByLevel(RiskLevel riskLevel) {
        return riskAnalysisRepository.findByRiskLevel(riskLevel);
    }

    @Override
    public List<RiskAnalysis> getRiskAnalysisByRecommendation(String recommendedAction) {
        return riskAnalysisRepository.findByRecommendedAction(recommendedAction);
    }

    @Override
    public List<RiskAnalysis> getAllRiskAnalyses() {
        return riskAnalysisRepository.findAll();
    }

    @Override
    public RiskAnalysis updateRiskAnalysis(RiskAnalysis riskAnalysis) {
        return riskAnalysisRepository.save(riskAnalysis);
    }

    @Override
    public void deleteRiskAnalysis(Long id) {
        riskAnalysisRepository.deleteById(id);
    }

    @Override
    public Double calculateCreditRiskScore(Long borrowerId) {
        Optional<Borrower> borrower = borrowerRepository.findById(borrowerId);
        if (borrower.isPresent()) {
            Integer creditScore = borrower.get().getCreditScore();
            if (creditScore >= 750) return 20.0;
            else if (creditScore >= 700) return 35.0;
            else if (creditScore >= 650) return 50.0;
            else if (creditScore >= 600) return 70.0;
            else return 90.0;
        }
        return 100.0;
    }

    @Override
    public Double calculateDebtToIncomeRatio(Long borrowerId) {
        Optional<Borrower> borrower = borrowerRepository.findById(borrowerId);
        if (borrower.isPresent()) {
            Double totalDebts = borrower.get().getTotalDebts() != null ? borrower.get().getTotalDebts() : 0.0;
            Double monthlyIncome = borrower.get().getMonthlyIncome();
            Double ratio = (totalDebts / monthlyIncome) * 100;
            
            if (ratio <= 36) return 20.0;
            else if (ratio <= 50) return 40.0;
            else if (ratio <= 63) return 60.0;
            else return 80.0;
        }
        return 100.0;
    }

    private Double calculateEmploymentStabilityScore(Borrower borrower) {
        Integer yearsOfEmployment = borrower.getYearsOfEmployment() != null ? borrower.getYearsOfEmployment() : 0;
        
        if (yearsOfEmployment >= 5) return 30.0;
        else if (yearsOfEmployment >= 3) return 50.0;
        else if (yearsOfEmployment >= 1) return 70.0;
        else return 90.0;
    }

    private RiskLevel determineRiskLevel(Double riskScore) {
        if (riskScore <= 35) return RiskLevel.LOW;
        else if (riskScore <= 65) return RiskLevel.MEDIUM;
        else return RiskLevel.HIGH;
    }

    private String getRecommendedAction(RiskLevel riskLevel) {
        switch (riskLevel) {
            case LOW:
                return "APPROVE";
            case MEDIUM:
                return "MANUAL_REVIEW";
            case HIGH:
                return "REJECT";
            default:
                return "MANUAL_REVIEW";
        }
    }
}

