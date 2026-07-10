package com.ruzekiel.contract_ai_platform.service;

import com.ruzekiel.contract_ai_platform.dto.*;
import com.ruzekiel.contract_ai_platform.entity.ContractAnalysis;

import java.util.List;

public interface ContractAIService {
    
    // Behavior 1: Ingestion Intelligence
    ContractAnalysis ingestContract(Long contractId) throws Exception;
    ContractIngestionStatusDTO getIngestionStatus(Long contractId);
    
    // Behavior 2: Retrieval-Based Question Answering
    ContractAnswerDTO answerQuestion(ContractQuestionDTO question);
    
    // Behavior 3: Risk Analysis
    ContractRiskAnalysisDTO analyzeRisk(Long contractId);
    
    // Behavior 4: Structured Data Extraction
    ContractStructuredDataDTO extractStructuredData(Long contractId);
    
    // Behavior 5: Comparison Intelligence
    ContractComparisonDTO compareContracts(Long contract1Id, Long contract2Id);
    
    // Helper methods
    List<String> extractContractChunks(String contractText, int chunkSize);
    List<float[]> generateEmbeddings(List<String> chunks);
    List<String> findRelevantChunks(String question, Long contractId, int topK);
}
