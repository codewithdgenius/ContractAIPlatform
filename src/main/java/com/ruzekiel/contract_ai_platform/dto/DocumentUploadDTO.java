package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Document upload
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentUploadDTO {
    private Long mortgageId;
    private Long borrowerId;
    private String fileName;
    private String fileType;  // PDF, DOCX, JPG, PNG
    private String documentType;  // ID_PROOF, INCOME_PROOF, etc.
    private Long fileSize;
    private String s3Url;
    private String localFilePath;
}

