package com.ruzekiel.contract_ai_platform.service;

import com.ruzekiel.contract_ai_platform.entity.Document;
import java.util.Optional;
import java.util.List;

/**
 * Service interface for Document management
 */
public interface DocumentService {
    Document uploadDocument(Document document);
    Optional<Document> getDocumentById(Long id);
    List<Document> getDocumentsByMortgageId(Long mortgageId);
    List<Document> getDocumentsByBorrowerId(Long borrowerId);
    List<Document> getDocumentsByType(String documentType);
    List<Document> getUnverifiedDocuments(Long mortgageId);
    List<Document> getAllDocuments();
    Document updateDocument(Document document);
    void deleteDocument(Long id);
    Document verifyDocument(Long documentId, Long verifiedByUserId);
    Document rejectDocument(Long documentId, Long rejectedByUserId);
}

