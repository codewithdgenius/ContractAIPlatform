package com.ruzekiel.contract_ai_platform.mapper;

import com.ruzekiel.contract_ai_platform.dto.DocumentResponseDTO;
import com.ruzekiel.contract_ai_platform.entity.Document;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Document and DocumentResponseDTO
 */
@Component
public class DocumentMapper {

    public DocumentResponseDTO toDocumentResponseDTO(Document document) {
        if (document == null) {
            return null;
        }
        return DocumentResponseDTO.builder()
                .id(document.getId())
                .mortgageId(document.getMortgage().getId())
                .borrowerId(document.getBorrower().getId())
                .fileName(document.getFileName())
                .fileType(document.getFileType())
                .documentType(document.getDocumentType())
                .fileSize(document.getFileSize())
                .s3Url(document.getS3Url())
                .localFilePath(document.getLocalFilePath())
                .uploadedBy(document.getUploadedBy().getEmail())
                .uploadedAt(document.getUploadedAt())
                .isVerified(document.getIsVerified())
                .verifiedAt(document.getVerifiedAt())
                .verifiedBy(document.getVerifiedBy() != null ? document.getVerifiedBy().getEmail() : null)
                .build();
    }
}

