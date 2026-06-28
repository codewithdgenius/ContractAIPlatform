package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.entity.RiskAnalysis;
import com.ruzekiel.contract_ai_platform.entity.RiskAnalysis.RiskLevel;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.service.RiskAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for Risk Analysis
 */
@RestController
@RequestMapping("/api/v1/risk-analysis")
@CrossOrigin(origins = "*", maxAge = 3600)
public class RiskAnalysisController {

    @Autowired
    private RiskAnalysisService riskAnalysisService;

    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<RiskAnalysis>> performRiskAnalysis(
            @RequestParam Long mortgageId, @RequestParam Long analyzedByUserId) {
        RiskAnalysis analysis = riskAnalysisService.performRiskAnalysis(mortgageId, analyzedByUserId);
        if (analysis == null) {
            throw new ResourceNotFoundException("Failed to perform risk analysis");
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(analysis, "Risk analysis completed"));
    }

    @GetMapping("/mortgage/{mortgageId}")
    public ResponseEntity<ApiResponse<RiskAnalysis>> getRiskAnalysisByMortgage(@PathVariable Long mortgageId) {
        Optional<RiskAnalysis> analysis = riskAnalysisService.getRiskAnalysisByMortgageId(mortgageId);
        if (!analysis.isPresent()) {
            throw new ResourceNotFoundException("Risk analysis not found for mortgage: " + mortgageId);
        }
        return ResponseEntity.ok(ApiResponse.success(analysis.get(), "Risk analysis retrieved"));
    }

    @GetMapping("/level/{level}")
    public ResponseEntity<ApiResponse<List<RiskAnalysis>>> getRiskAnalysisByLevel(@PathVariable String level) {
        try {
            RiskLevel riskLevel = RiskLevel.valueOf(level.toUpperCase());
            List<RiskAnalysis> analyses = riskAnalysisService.getRiskAnalysisByLevel(riskLevel);
            return ResponseEntity.ok(ApiResponse.success(analyses, "Risk analyses retrieved"));
        } catch (IllegalArgumentException e) {
            throw new ResourceNotFoundException("Invalid risk level: " + level);
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RiskAnalysis>>> getAllRiskAnalyses() {
        List<RiskAnalysis> analyses = riskAnalysisService.getAllRiskAnalyses();
        return ResponseEntity.ok(ApiResponse.success(analyses, "All risk analyses retrieved"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteRiskAnalysis(@PathVariable Long id) {
        riskAnalysisService.deleteRiskAnalysis(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Risk analysis deleted"));
    }
}

