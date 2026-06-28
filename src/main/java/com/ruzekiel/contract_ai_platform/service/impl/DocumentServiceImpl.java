package com.ruzekiel.contract_ai_platform.service.impl;

import com.ruzekiel.contract_ai_platform.entity.Document;
import com.ruzekiel.contract_ai_platform.repository.DocumentRepository;
import com.ruzekiel.contract_ai_platform.repository.UserRepository;
import com.ruzekiel.contract_ai_platform.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

/**
 * Service implementation for Document management
 */
@Service
public class DocumentServiceImpl implements DocumentService {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Document uploadDocument(Document document) {
        return documentRepository.save(document);
    }

    @Override
    public Optional<Document> getDocumentById(Long id) {
        return documentRepository.findById(id);
    }

    @Override
    public List<Document> getDocumentsByMortgageId(Long mortgageId) {
        return documentRepository.findByMortgageId(mortgageId);
    }

    @Override
    public List<Document> getDocumentsByBorrowerId(Long borrowerId) {
        return documentRepository.findByBorrowerId(borrowerId);
    }

    @Override
    public List<Document> getDocumentsByType(String documentType) {
        return documentRepository.findByDocumentType(documentType);
    }

    @Override
    public List<Document> getUnverifiedDocuments(Long mortgageId) {
        return documentRepository.findByMortgageIdAndIsVerified(mortgageId, false);
    }

    @Override
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    @Override
    public Document updateDocument(Document document) {
        return documentRepository.save(document);
    }

    @Override
    public void deleteDocument(Long id) {
        documentRepository.deleteById(id);
    }

    @Override
    public Document verifyDocument(Long documentId, Long verifiedByUserId) {
        Optional<Document> document = documentRepository.findById(documentId);
        if (document.isPresent()) {
            Document d = document.get();
            d.setIsVerified(true);
            d.setVerifiedAt(LocalDateTime.now());
            d.setVerifiedBy(userRepository.findById(verifiedByUserId).orElse(null));
            return documentRepository.save(d);
        }
        return null;
    }

    @Override
    public Document rejectDocument(Long documentId, Long rejectedByUserId) {
        Optional<Document> document = documentRepository.findById(documentId);
        if (document.isPresent()) {
            Document d = document.get();
            d.setIsVerified(false);
            d.setVerifiedBy(null);
            d.setVerifiedAt(null);
            return documentRepository.save(d);
        }
        return null;
    }
}

