package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.dto.DocumentUploadDTO;
import com.ruzekiel.contract_ai_platform.entity.Document;
import com.ruzekiel.contract_ai_platform.entity.User;
import com.ruzekiel.contract_ai_platform.entity.Mortgage;
import com.ruzekiel.contract_ai_platform.entity.Borrower;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.service.DocumentService;
import com.ruzekiel.contract_ai_platform.repository.UserRepository;
import com.ruzekiel.contract_ai_platform.repository.MortgageRepository;
import com.ruzekiel.contract_ai_platform.repository.BorrowerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for Document Management
 */
@RestController
@RequestMapping("/api/v1/documents")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MortgageRepository mortgageRepository;

    @Autowired
    private BorrowerRepository borrowerRepository;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Document>> uploadDocument(
            @RequestBody DocumentUploadDTO documentDTO, @RequestParam Long uploadedByUserId) {
        
        Optional<User> user = userRepository.findById(uploadedByUserId);
        if (!user.isPresent()) {
            throw new ResourceNotFoundException("User not found: " + uploadedByUserId);
        }

        Optional<Mortgage> mortgage = mortgageRepository.findById(documentDTO.getMortgageId());
        if (!mortgage.isPresent()) {
            throw new ResourceNotFoundException("Mortgage not found: " + documentDTO.getMortgageId());
        }

        Optional<Borrower> borrower = borrowerRepository.findById(documentDTO.getBorrowerId());
        if (!borrower.isPresent()) {
            throw new ResourceNotFoundException("Borrower not found: " + documentDTO.getBorrowerId());
        }

        Document document = Document.builder()
                .mortgage(mortgage.get())
                .borrower(borrower.get())
                .fileName(documentDTO.getFileName())
                .fileType(documentDTO.getFileType())
                .documentType(documentDTO.getDocumentType())
                .fileSize(documentDTO.getFileSize())
                .s3Url(documentDTO.getS3Url())
                .localFilePath(documentDTO.getLocalFilePath())
                .uploadedBy(user.get())
                .build();

        Document uploadedDocument = documentService.uploadDocument(document);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(uploadedDocument, "Document uploaded"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Document>> getDocumentById(@PathVariable Long id) {
        Optional<Document> document = documentService.getDocumentById(id);
        if (!document.isPresent()) {
            throw new ResourceNotFoundException("Document not found: " + id);
        }
        return ResponseEntity.ok(ApiResponse.success(document.get(), "Document retrieved"));
    }

    @GetMapping("/mortgage/{mortgageId}")
    public ResponseEntity<ApiResponse<List<Document>>> getDocumentsByMortgage(@PathVariable Long mortgageId) {
        List<Document> documents = documentService.getDocumentsByMortgageId(mortgageId);
        return ResponseEntity.ok(ApiResponse.success(documents, "Documents retrieved"));
    }

    @GetMapping("/borrower/{borrowerId}")
    public ResponseEntity<ApiResponse<List<Document>>> getDocumentsByBorrower(@PathVariable Long borrowerId) {
        List<Document> documents = documentService.getDocumentsByBorrowerId(borrowerId);
        return ResponseEntity.ok(ApiResponse.success(documents, "Documents retrieved"));
    }

    @GetMapping()
    public ResponseEntity<ApiResponse<List<Document>>> getAllDocuments() {
        List<Document> documents = documentService.getAllDocuments();
        return ResponseEntity.ok(ApiResponse.success(documents, "All documents retrieved"));
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<Document>> verifyDocument(
            @PathVariable Long id, @RequestParam Long verifiedByUserId) {
        Document document = documentService.verifyDocument(id, verifiedByUserId);
        if (document == null) {
            throw new ResourceNotFoundException("Document not found: " + id);
        }
        return ResponseEntity.ok(ApiResponse.success(document, "Document verified"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteDocument(@PathVariable Long id) {
        Optional<Document> document = documentService.getDocumentById(id);
        if (!document.isPresent()) {
            throw new ResourceNotFoundException("Document not found: " + id);
        }
        documentService.deleteDocument(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Document deleted"));
    }
}

