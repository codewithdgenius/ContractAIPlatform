package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * DTO for Document response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentResponseDTO {
    private Long id;
    private Long mortgageId;
    private Long borrowerId;
    private String fileName;
    private String fileType;
    private String documentType;
    private Long fileSize;
    private String s3Url;
    private String localFilePath;
    private String uploadedBy;
    private LocalDateTime uploadedAt;
    private Boolean isVerified;
    private LocalDateTime verifiedAt;
    private String verifiedBy;
}

