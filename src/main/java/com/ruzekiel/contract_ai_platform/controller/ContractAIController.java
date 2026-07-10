package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.*;
import com.ruzekiel.contract_ai_platform.entity.ContractAnalysis;
import com.ruzekiel.contract_ai_platform.service.ContractAIService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/contracts/ai")
public class ContractAIController {

    @Autowired
    private ContractAIService contractAIService;

    // BEHAVIOR 1: Ingestion Intelligence — analyze and build contract profile
    @PostMapping("/{contractId}/ingest")
    public ResponseEntity<ApiResponse<ContractAnalysis>> ingestContract(@PathVariable Long contractId) throws Exception {
        ContractAnalysis analysis = contractAIService.ingestContract(contractId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(analysis, "Contract ingested and analyzed successfully"));
    }

    @GetMapping("/{contractId}/ingest/status")
    public ResponseEntity<ApiResponse<ContractIngestionStatusDTO>> getIngestionStatus(@PathVariable Long contractId) {
        return ResponseEntity.ok(ApiResponse.success(
                contractAIService.getIngestionStatus(contractId), "Ingestion status retrieved"));
    }

    // BEHAVIOR 2: Retrieval-Based Question Answering
    @PostMapping("/ask")
    public ResponseEntity<ApiResponse<ContractAnswerDTO>> askQuestion(
            @Valid @RequestBody ContractQuestionDTO questionDTO) {
        return ResponseEntity.ok(ApiResponse.success(
                contractAIService.answerQuestion(questionDTO), "Question answered"));
    }

    // BEHAVIOR 3: Risk Analysis
    @GetMapping("/{contractId}/risk")
    public ResponseEntity<ApiResponse<ContractRiskAnalysisDTO>> analyzeRisk(@PathVariable Long contractId) {
        return ResponseEntity.ok(ApiResponse.success(
                contractAIService.analyzeRisk(contractId), "Risk analysis retrieved"));
    }

    // BEHAVIOR 4: Structured Data Extraction
    @GetMapping("/{contractId}/structured-data")
    public ResponseEntity<ApiResponse<ContractStructuredDataDTO>> extractStructuredData(
            @PathVariable Long contractId) {
        return ResponseEntity.ok(ApiResponse.success(
                contractAIService.extractStructuredData(contractId), "Structured data extracted"));
    }

    // BEHAVIOR 5: Comparison Intelligence
    @GetMapping("/compare")
    public ResponseEntity<ApiResponse<ContractComparisonDTO>> compareContracts(
            @RequestParam Long contract1Id, @RequestParam Long contract2Id) {
        return ResponseEntity.ok(ApiResponse.success(
                contractAIService.compareContracts(contract1Id, contract2Id), "Comparison completed"));
    }
}
