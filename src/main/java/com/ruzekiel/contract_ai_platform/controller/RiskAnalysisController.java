package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.entity.RiskAnalysis;
import com.ruzekiel.contract_ai_platform.entity.RiskAnalysis.RiskLevel;
import com.ruzekiel.contract_ai_platform.exception.BusinessException;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.service.RiskAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/v1/risk-analysis")
public class RiskAnalysisController {

    @Autowired
    private RiskAnalysisService riskAnalysisService;

    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<RiskAnalysis>> performRiskAnalysis(
            @RequestParam Long mortgageId, @RequestParam Long analyzedByUserId) {
        RiskAnalysis analysis = riskAnalysisService.performRiskAnalysis(mortgageId, analyzedByUserId);
        if (analysis == null) throw new BusinessException("Failed to perform risk analysis. Check mortgage and user IDs.");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(analysis, "Risk analysis completed successfully"));
    }

    @GetMapping("/mortgage/{mortgageId}")
    public ResponseEntity<ApiResponse<RiskAnalysis>> getRiskAnalysisByMortgage(@PathVariable Long mortgageId) {
        return riskAnalysisService.getRiskAnalysisByMortgageId(mortgageId)
                .map(a -> ResponseEntity.ok(ApiResponse.success(a, "Risk analysis retrieved")))
                .orElseThrow(() -> new ResourceNotFoundException("Risk analysis not found for mortgage: " + mortgageId));
    }

    @GetMapping("/level/{level}")
    public ResponseEntity<ApiResponse<List<RiskAnalysis>>> getRiskAnalysisByLevel(@PathVariable String level) {
        try {
            RiskLevel riskLevel = RiskLevel.valueOf(level.toUpperCase(Locale.ROOT));
            return ResponseEntity.ok(ApiResponse.success(
                    riskAnalysisService.getRiskAnalysisByLevel(riskLevel), "Risk analyses retrieved"));
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Invalid risk level: " + level + ". Valid values: LOW, MEDIUM, HIGH", e);
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RiskAnalysis>>> getAllRiskAnalyses() {
        return ResponseEntity.ok(ApiResponse.success(
                riskAnalysisService.getAllRiskAnalyses(), "Risk analyses retrieved"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteRiskAnalysis(@PathVariable Long id) {
        riskAnalysisService.getRiskAnalysisById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Risk analysis not found: " + id));
        riskAnalysisService.deleteRiskAnalysis(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Risk analysis deleted successfully"));
    }
}
