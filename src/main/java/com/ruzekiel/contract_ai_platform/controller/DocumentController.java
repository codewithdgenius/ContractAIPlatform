package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.entity.Borrower;
import com.ruzekiel.contract_ai_platform.entity.Document;
import com.ruzekiel.contract_ai_platform.entity.Mortgage;
import com.ruzekiel.contract_ai_platform.entity.User;
import com.ruzekiel.contract_ai_platform.exception.BusinessException;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.service.BorrowerService;
import com.ruzekiel.contract_ai_platform.service.DocumentService;
import com.ruzekiel.contract_ai_platform.service.MortgageService;
import com.ruzekiel.contract_ai_platform.service.impl.S3Service;
import com.ruzekiel.contract_ai_platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private UserService userService;

    @Autowired
    private MortgageService mortgageService;

    @Autowired
    private BorrowerService borrowerService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Document>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam Long mortgageId,
            @RequestParam Long borrowerId,
            @RequestParam Long uploadedByUserId,
            @RequestParam String documentType) {

        User user = userService.getUserById(uploadedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + uploadedByUserId));
        Mortgage mortgage = mortgageService.getMortgageById(mortgageId)
                .orElseThrow(() -> new ResourceNotFoundException("Mortgage not found: " + mortgageId));
        Borrower borrower = borrowerService.getBorrowerById(borrowerId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found: " + borrowerId));

        String s3Url;
        try {
            s3Url = s3Service.uploadFile(file);
        } catch (Exception e) {
            throw new BusinessException("Failed to upload file to S3: " + e.getMessage(), e);
        }

        Document document = Document.builder()
                .mortgage(mortgage)
                .borrower(borrower)
                .fileName(file.getOriginalFilename())
                .fileType(file.getContentType())
                .documentType(documentType)
                .fileSize(file.getSize())
                .s3Url(s3Url)
                .uploadedBy(user)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(documentService.uploadDocument(document), "Document uploaded successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Document>> getDocumentById(@PathVariable Long id) {
        return documentService.getDocumentById(id)
                .map(d -> ResponseEntity.ok(ApiResponse.success(d, "Document retrieved")))
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
    }

    @GetMapping("/mortgage/{mortgageId}")
    public ResponseEntity<ApiResponse<List<Document>>> getDocumentsByMortgage(@PathVariable Long mortgageId) {
        return ResponseEntity.ok(ApiResponse.success(
                documentService.getDocumentsByMortgageId(mortgageId), "Documents retrieved"));
    }

    @GetMapping("/borrower/{borrowerId}")
    public ResponseEntity<ApiResponse<List<Document>>> getDocumentsByBorrower(@PathVariable Long borrowerId) {
        return ResponseEntity.ok(ApiResponse.success(
                documentService.getDocumentsByBorrowerId(borrowerId), "Documents retrieved"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Document>>> getAllDocuments() {
        return ResponseEntity.ok(ApiResponse.success(documentService.getAllDocuments(), "Documents retrieved"));
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<ApiResponse<Document>> verifyDocument(
            @PathVariable Long id, @RequestParam Long verifiedByUserId) {
        documentService.getDocumentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
        Document document = documentService.verifyDocument(id, verifiedByUserId);
        if (document == null) throw new BusinessException("Failed to verify document");
        return ResponseEntity.ok(ApiResponse.success(document, "Document verified successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteDocument(@PathVariable Long id) {
        Document document = documentService.getDocumentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found: " + id));
        if (document.getS3Url() != null) {
            s3Service.deleteFile(document.getS3Url());
        }
        documentService.deleteDocument(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Document deleted successfully"));
    }
}
