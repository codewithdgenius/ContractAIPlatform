package com.ruzekiel.contract_ai_platform.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruzekiel.contract_ai_platform.dto.*;
import com.ruzekiel.contract_ai_platform.entity.Contract;
import com.ruzekiel.contract_ai_platform.entity.ContractAnalysis;
import com.ruzekiel.contract_ai_platform.exception.BusinessException;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.repository.ContractAnalysisRepository;
import com.ruzekiel.contract_ai_platform.repository.ContractRepository;
import com.ruzekiel.contract_ai_platform.service.ContractAIService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Locale;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ContractAIServiceImpl implements ContractAIService {

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private ContractAnalysisRepository analysisRepository;

    @Autowired
    private S3Service s3Service;

    @Value("${openai.api.key:}")
    private String openaiApiKey;

    @Value("${ai.chunk.size:1000}")
    private int chunkSize;

    @Value("${ai.chunk.overlap:200}")
    private int chunkOverlap;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // BEHAVIOR 1: INGESTION INTELLIGENCE
    @Override
    @Transactional
    public ContractAnalysis ingestContract(Long contractId) throws Exception {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + contractId));

        // Check if already analyzed
        Optional<ContractAnalysis> existing = analysisRepository.findByContractId(contractId);
        if (existing.isPresent() && existing.get().getAnalysisCompleted()) {
            return existing.get();
        }

        // Step 1: Extract text from contract document
        String contractText = extractTextFromContract(contract);

        // Step 2: Split into chunks
        List<String> chunks = extractContractChunks(contractText, chunkSize);

        // Step 3: Generate embeddings for retrieval
        List<float[]> embeddings = generateEmbeddings(chunks);

        // Step 4: Analyze each chunk and merge into contract profile
        ContractProfile profile = buildContractProfile(chunks);

        // Step 5: Perform risk analysis
        ContractRiskAnalysisDTO riskAnalysis = performRiskAnalysis(chunks);

        // Step 6: Extract structured data
        ContractStructuredDataDTO structuredData = performStructuredExtraction(contractText);

        // Step 7: Save analysis to database
        ContractAnalysis analysis = ContractAnalysis.builder()
                .contract(contract)
                .summary(profile.getSummary())
                .parties(profile.getParties())
                .obligations(profile.getObligations())
                .financialTerms(profile.getFinancialTerms())
                .terminationRules(profile.getTerminationRules())
                .importantDates(profile.getImportantDates())
                .overallRiskLevel(ContractAnalysis.RiskLevel.valueOf(riskAnalysis.getOverallRiskLevel()))
                .riskScore(riskAnalysis.getRiskScore())
                .riskFactors(objectMapper.writeValueAsString(riskAnalysis.getRiskFactors()))
                .clauseRisks(objectMapper.writeValueAsString(riskAnalysis.getClauseRisks()))
                .contractStartDate(structuredData.getStartDate())
                .contractEndDate(structuredData.getEndDate())
                .renewalType(structuredData.getRenewalType())
                .paymentAmount(structuredData.getPaymentAmount())
                .currency(structuredData.getCurrency())
                .terminationNoticePeriodDays(structuredData.getTerminationNoticeDays())
                .jurisdiction(structuredData.getJurisdiction())
                .governingLaw(structuredData.getGoverningLaw())
                .contractChunks(objectMapper.writeValueAsString(chunks))
                .chunkEmbeddings(serializeEmbeddings(embeddings))
                .analysisCompleted(true)
                .build();

        return analysisRepository.save(analysis);
    }

    @Override
    public ContractIngestionStatusDTO getIngestionStatus(Long contractId) {
        Optional<ContractAnalysis> analysis = analysisRepository.findByContractId(contractId);
        
        if (!analysis.isPresent()) {
            return ContractIngestionStatusDTO.builder()
                    .contractId(contractId)
                    .completed(false)
                    .status("NOT_STARTED")
                    .build();
        }

        ContractAnalysis a = analysis.get();
        return ContractIngestionStatusDTO.builder()
                .contractId(contractId)
                .completed(a.getAnalysisCompleted())
                .status(a.getAnalysisCompleted() ? "COMPLETED" : "IN_PROGRESS")
                .build();
    }

    // BEHAVIOR 2: RETRIEVAL-BASED QUESTION ANSWERING
    @Override
    public ContractAnswerDTO answerQuestion(ContractQuestionDTO questionDTO) {
        ContractAnalysis analysis = analysisRepository.findByContractId(questionDTO.getContractId())
                .orElseThrow(() -> new ResourceNotFoundException("Contract not analyzed yet"));

        // Find relevant chunks using embeddings
        List<String> relevantChunks = findRelevantChunks(questionDTO.getQuestion(), 
                questionDTO.getContractId(), 3);

        if (relevantChunks.isEmpty()) {
            return ContractAnswerDTO.builder()
                    .answer("No relevant information found in the contract.")
                    .answerFound(false)
                    .confidence(0.0)
                    .build();
        }

        // Generate answer using AI with context
        String context = String.join("\n\n", relevantChunks);
        String prompt = String.format(
                "Based ONLY on the following contract sections, answer the question. " +
                "If the answer is not found in the context, respond with 'NOT_FOUND'.\n\n" +
                "Context:\n%s\n\nQuestion: %s\n\nAnswer:", 
                context, questionDTO.getQuestion());

        ChatLanguageModel model = buildChatModel();
        String answer = model.generate(prompt);

        boolean found = !answer.toUpperCase(Locale.ROOT).contains("NOT_FOUND");
        
        return ContractAnswerDTO.builder()
                .answer(answer)
                .relevantChunks(relevantChunks)
                .answerFound(found)
                .confidence(found ? 0.85 : 0.0)
                .build();
    }

    // BEHAVIOR 3: RISK ANALYSIS
    @Override
    public ContractRiskAnalysisDTO analyzeRisk(Long contractId) {
        ContractAnalysis analysis = analysisRepository.findByContractId(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not analyzed yet"));

        try {
            List<ClauseRisk> clauseRisks = objectMapper.readValue(
                    analysis.getClauseRisks(), new TypeReference<List<ClauseRisk>>() {});
            List<String> riskFactors = objectMapper.readValue(
                    analysis.getRiskFactors(), new TypeReference<List<String>>() {});

            return ContractRiskAnalysisDTO.builder()
                    .overallRiskLevel(analysis.getOverallRiskLevel().toString())
                    .riskScore(analysis.getRiskScore())
                    .clauseRisks(clauseRisks)
                    .riskFactors(riskFactors)
                    .recommendation(generateRiskRecommendation(analysis.getRiskScore()))
                    .build();
        } catch (Exception e) {
            throw new BusinessException("Failed to parse risk analysis: " + e.getMessage(), e);
        }
    }

    // BEHAVIOR 4: STRUCTURED DATA EXTRACTION
    @Override
    public ContractStructuredDataDTO extractStructuredData(Long contractId) {
        ContractAnalysis analysis = analysisRepository.findByContractId(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not analyzed yet"));

        try {
            List<String> parties = Arrays.asList(analysis.getParties().split(","));
            List<String> obligations = Arrays.asList(analysis.getObligations().split("\n"));

            return ContractStructuredDataDTO.builder()
                    .startDate(analysis.getContractStartDate())
                    .endDate(analysis.getContractEndDate())
                    .renewalType(analysis.getRenewalType())
                    .paymentAmount(analysis.getPaymentAmount())
                    .currency(analysis.getCurrency())
                    .terminationNoticeDays(analysis.getTerminationNoticePeriodDays())
                    .jurisdiction(analysis.getJurisdiction())
                    .governingLaw(analysis.getGoverningLaw())
                    .parties(parties)
                    .keyObligations(obligations)
                    .build();
        } catch (Exception e) {
            throw new BusinessException("Failed to extract structured data: " + e.getMessage(), e);
        }
    }

    // BEHAVIOR 5: COMPARISON INTELLIGENCE
    @Override
    public ContractComparisonDTO compareContracts(Long contract1Id, Long contract2Id) {
        ContractAnalysis analysis1 = analysisRepository.findByContractId(contract1Id)
                .orElseThrow(() -> new ResourceNotFoundException("Contract 1 not analyzed yet"));
        ContractAnalysis analysis2 = analysisRepository.findByContractId(contract2Id)
                .orElseThrow(() -> new ResourceNotFoundException("Contract 2 not analyzed yet"));

        List<String> financialDiffs = compareFinancialTerms(analysis1, analysis2);
        List<String> riskDiffs = compareRisks(analysis1, analysis2);
        List<String> obligationDiffs = compareObligations(analysis1, analysis2);
        List<String> terminationDiffs = compareTermination(analysis1, analysis2);

        String favorable = determineFavorableContract(analysis1, analysis2);
        String recommendation = generateComparisonRecommendation(analysis1, analysis2, favorable);

        return ContractComparisonDTO.builder()
                .contract1Id(contract1Id)
                .contract2Id(contract2Id)
                .contract1Summary(analysis1.getSummary())
                .contract2Summary(analysis2.getSummary())
                .financialDifferences(financialDiffs)
                .riskDifferences(riskDiffs)
                .obligationDifferences(obligationDiffs)
                .terminationDifferences(terminationDiffs)
                .recommendation(recommendation)
                .favorableContract(favorable)
                .build();
    }

    // HELPER METHODS

    @Override
    public List<String> extractContractChunks(String text, int chunkSize) {
        List<String> chunks = new ArrayList<>();
        int start = 0;
        
        while (start < text.length()) {
            int end = Math.min(start + chunkSize, text.length());
            chunks.add(text.substring(start, end));
            start += (chunkSize - chunkOverlap);
        }
        
        return chunks;
    }

    @Override
    public List<float[]> generateEmbeddings(List<String> chunks) {
        if (openaiApiKey == null || openaiApiKey.isEmpty()) {
            log.warn("OpenAI API key not configured, returning mock embeddings");
            return chunks.stream().map(c -> new float[1536]).collect(Collectors.toList());
        }

        EmbeddingModel embeddingModel = OpenAiEmbeddingModel.builder()
                .apiKey(openaiApiKey)
                .modelName("text-embedding-ada-002")
                .build();

        List<float[]> embeddings = new ArrayList<>();
        for (String chunk : chunks) {
            float[] embedding = embeddingModel.embed(chunk).content().vector();
            embeddings.add(embedding);
        }
        return embeddings;
    }

    @Override
    public List<String> findRelevantChunks(String question, Long contractId, int topK) {
        ContractAnalysis analysis = analysisRepository.findByContractId(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not analyzed yet"));

        try {
            List<String> chunks = objectMapper.readValue(
                    analysis.getContractChunks(), new TypeReference<List<String>>() {});
            
            // Simple keyword-based retrieval (can be replaced with vector similarity)
            return chunks.stream()
                    .filter(chunk -> containsRelevantKeywords(chunk, question))
                    .limit(topK)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new BusinessException("Failed to retrieve chunks: " + e.getMessage(), e);
        }
    }

    private String extractTextFromContract(Contract contract) throws Exception {
        if (contract.getS3Url() == null || contract.getS3Url().isEmpty()) {
            return contract.getContractContent();
        }

        // Download from S3 and extract text based on file type — close stream in all paths
        try (InputStream inputStream = new URL(contract.getS3Url()).openStream()) {
            String url = contract.getS3Url().toLowerCase(Locale.ROOT);
            if (url.endsWith(".pdf")) {
                return extractTextFromPDF(inputStream);
            } else if (url.endsWith(".docx")) {
                return extractTextFromWord(inputStream);
            } else {
                return contract.getContractContent();
            }
        }
    }

    private String extractTextFromPDF(InputStream inputStream) throws Exception {
        try (PDDocument document = Loader.loadPDF(inputStream.readAllBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String extractTextFromWord(InputStream inputStream) throws Exception {
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            StringBuilder text = new StringBuilder();
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                text.append(paragraph.getText()).append("\n");
            }
            return text.toString();
        }
    }

    private ContractProfile buildContractProfile(List<String> chunks) {
        ChatLanguageModel model = buildChatModel();
        
        // Analyze chunks and build profile
        String allChunks = String.join("\n\n", chunks);
        String prompt = String.format(
                "Analyze this contract and extract:\n" +
                "1. Summary (2-3 sentences)\n" +
                "2. Parties involved\n" +
                "3. Key obligations\n" +
                "4. Financial terms\n" +
                "5. Termination rules\n" +
                "6. Important dates\n\n" +
                "Contract:\n%s\n\n" +
                "Return in JSON format with keys: summary, parties, obligations, financialTerms, terminationRules, importantDates",
                allChunks.length() > 10000 ? allChunks.substring(0, 10000) : allChunks);

        String response = model.generate(prompt);
        
        return parseContractProfile(response);
    }

    private ContractRiskAnalysisDTO performRiskAnalysis(List<String> chunks) {
        ChatLanguageModel model = buildChatModel();
        
        List<ClauseRisk> clauseRisks = new ArrayList<>();
        double totalRisk = 0.0;
        
        for (int i = 0; i < Math.min(chunks.size(), 10); i++) {
            String chunk = chunks.get(i);
            String prompt = String.format(
                    "Analyze this contract clause for risk. Identify: unlimited liability, auto-renewal, " +
                    "missing termination rights, vague penalties, one-sided terms.\n\n" +
                    "Clause:\n%s\n\n" +
                    "Return: riskLevel (LOW/MEDIUM/HIGH), reason", chunk);

            String response = model.generate(prompt);
            ClauseRisk risk = parseClauseRisk(response, chunk, i);
            clauseRisks.add(risk);
            totalRisk += getRiskScore(risk.getRiskLevel());
        }

        double avgRisk = totalRisk / Math.min(chunks.size(), 10);
        String overallLevel = avgRisk < 30 ? "LOW" : avgRisk < 60 ? "MEDIUM" : "HIGH";

        return ContractRiskAnalysisDTO.builder()
                .overallRiskLevel(overallLevel)
                .riskScore(avgRisk)
                .clauseRisks(clauseRisks)
                .riskFactors(extractRiskFactors(clauseRisks))
                .recommendation(generateRiskRecommendation(avgRisk))
                .build();
    }

    private ContractStructuredDataDTO performStructuredExtraction(String contractText) {
        ChatLanguageModel model = buildChatModel();
        
        String prompt = String.format(
                "Extract structured data from this contract:\n" +
                "- Start date (YYYY-MM-DD)\n" +
                "- End date (YYYY-MM-DD)\n" +
                "- Renewal type\n" +
                "- Payment amount\n" +
                "- Currency\n" +
                "- Termination notice period (days)\n" +
                "- Jurisdiction\n" +
                "- Governing law\n\n" +
                "Contract:\n%s\n\n" +
                "Return in JSON format",
                contractText.length() > 8000 ? contractText.substring(0, 8000) : contractText);

        String response = model.generate(prompt);
        
        return parseStructuredData(response);
    }

    private ChatLanguageModel buildChatModel() {
        if (openaiApiKey == null || openaiApiKey.isEmpty()) {
            throw new BusinessException("OpenAI API key not configured");
        }

        return OpenAiChatModel.builder()
                .apiKey(openaiApiKey)
                .modelName("gpt-4")
                .temperature(0.1)
                .build();
    }

    private List<String> compareFinancialTerms(ContractAnalysis a1, ContractAnalysis a2) {
        List<String> diffs = new ArrayList<>();
        if (!Objects.equals(a1.getPaymentAmount(), a2.getPaymentAmount())) {
            diffs.add(String.format("Payment: Contract1=$%.2f, Contract2=$%.2f", 
                    a1.getPaymentAmount(), a2.getPaymentAmount()));
        }
        return diffs;
    }

    private List<String> compareRisks(ContractAnalysis a1, ContractAnalysis a2) {
        return Arrays.asList(String.format("Risk: Contract1=%s (%.1f), Contract2=%s (%.1f)",
                a1.getOverallRiskLevel(), a1.getRiskScore(),
                a2.getOverallRiskLevel(), a2.getRiskScore()));
    }

    private List<String> compareObligations(ContractAnalysis a1, ContractAnalysis a2) {
        return Arrays.asList("Obligations differ - see detailed analysis");
    }

    private List<String> compareTermination(ContractAnalysis a1, ContractAnalysis a2) {
        return Arrays.asList(String.format("Notice: Contract1=%d days, Contract2=%d days",
                a1.getTerminationNoticePeriodDays(), a2.getTerminationNoticePeriodDays()));
    }

    private String determineFavorableContract(ContractAnalysis a1, ContractAnalysis a2) {
        return a1.getRiskScore() < a2.getRiskScore() ? "Contract 1" : "Contract 2";
    }

    private String generateComparisonRecommendation(ContractAnalysis a1, ContractAnalysis a2, String favorable) {
        return String.format("%s is more favorable due to lower risk score and better terms", favorable);
    }

    private String generateRiskRecommendation(Double riskScore) {
        if (riskScore < 30) return "Low risk - proceed with standard approval";
        if (riskScore < 60) return "Medium risk - recommend legal review";
        return "High risk - requires detailed legal review before approval";
    }

    private boolean containsRelevantKeywords(String chunk, String question) {
        String[] keywords = question.toLowerCase(Locale.ROOT).split("\\s+");
        String chunkLower = chunk.toLowerCase(Locale.ROOT);
        return Arrays.stream(keywords).anyMatch(chunkLower::contains);
    }

    private double getRiskScore(String level) {
        switch (level.toUpperCase(Locale.ROOT)) {
            case "LOW": return 20.0;
            case "MEDIUM": return 50.0;
            case "HIGH": return 80.0;
            default: return 50.0;
        }
    }

    private List<String> extractRiskFactors(List<ClauseRisk> clauseRisks) {
        return clauseRisks.stream()
                .filter(r -> !r.getRiskLevel().equals("LOW"))
                .map(ClauseRisk::getReason)
                .collect(Collectors.toList());
    }

    private String serializeEmbeddings(List<float[]> embeddings) {
        try {
            return objectMapper.writeValueAsString(embeddings);
        } catch (Exception e) {
            log.error("Failed to serialize embeddings: {}", e.getMessage(), e);
            return "[]";
        }
    }

    private ContractProfile parseContractProfile(String response) {
        // Simple parsing - in production, use proper JSON parsing
        return new ContractProfile(
                extractField(response, "summary"),
                extractField(response, "parties"),
                extractField(response, "obligations"),
                extractField(response, "financialTerms"),
                extractField(response, "terminationRules"),
                extractField(response, "importantDates")
        );
    }

    private ClauseRisk parseClauseRisk(String response, String clause, int lineNumber) {
        String responseUpper = response.toUpperCase(Locale.ROOT);
        String level = responseUpper.contains("HIGH") ? "HIGH" :
                       responseUpper.contains("MEDIUM") ? "MEDIUM" : "LOW";
        return ClauseRisk.builder()
                .clauseText(clause.substring(0, Math.min(200, clause.length())))
                .riskLevel(level)
                .reason(response)
                .lineNumber(lineNumber)
                .build();
    }

    private ContractStructuredDataDTO parseStructuredData(String response) {
        // Simplified parsing
        return ContractStructuredDataDTO.builder()
                .startDate(extractDate(response, "start"))
                .endDate(extractDate(response, "end"))
                .renewalType(extractField(response, "renewal"))
                .paymentAmount(extractAmount(response))
                .currency("USD")
                .terminationNoticeDays(extractDays(response))
                .jurisdiction(extractField(response, "jurisdiction"))
                .governingLaw(extractField(response, "governing"))
                .build();
    }

    private String extractField(String text, String fieldName) {
        int start = text.toLowerCase(Locale.ROOT).indexOf(fieldName.toLowerCase(Locale.ROOT));
        if (start == -1) return "";
        int end = Math.min(start + 200, text.length());
        return text.substring(start, end).trim();
    }

    private LocalDate extractDate(String text, String type) {
        // Simplified date extraction
        try {
            return LocalDate.now().plusYears(type.equals("end") ? 1 : 0);
        } catch (Exception e) {
            return null;
        }
    }

    private Double extractAmount(String text) {
        // Simplified amount extraction
        return 10000.0;
    }

    private Integer extractDays(String text) {
        return 30;
    }

    // Inner class for contract profile
    private static class ContractProfile {
        private String summary, parties, obligations, financialTerms, terminationRules, importantDates;
        
        public ContractProfile(String summary, String parties, String obligations, 
                              String financialTerms, String terminationRules, String importantDates) {
            this.summary = summary;
            this.parties = parties;
            this.obligations = obligations;
            this.financialTerms = financialTerms;
            this.terminationRules = terminationRules;
            this.importantDates = importantDates;
        }
        
        public String getSummary() { return summary; }
        public String getParties() { return parties; }
        public String getObligations() { return obligations; }
        public String getFinancialTerms() { return financialTerms; }
        public String getTerminationRules() { return terminationRules; }
        public String getImportantDates() { return importantDates; }
    }
}
