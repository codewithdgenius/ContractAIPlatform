package com.ruzekiel.contract_ai_platform.repository;

import com.ruzekiel.contract_ai_platform.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository for Document entity
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByMortgageId(Long mortgageId);
    List<Document> findByBorrowerId(Long borrowerId);
    List<Document> findByDocumentType(String documentType);
    List<Document> findByMortgageIdAndIsVerified(Long mortgageId, Boolean isVerified);
}

