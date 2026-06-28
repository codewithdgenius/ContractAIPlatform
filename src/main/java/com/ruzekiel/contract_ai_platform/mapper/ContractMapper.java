package com.ruzekiel.contract_ai_platform.mapper;

import com.ruzekiel.contract_ai_platform.dto.ContractResponseDTO;
import com.ruzekiel.contract_ai_platform.entity.Contract;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Contract and ContractResponseDTO
 */
@Component
public class ContractMapper {

    public ContractResponseDTO toContractResponseDTO(Contract contract) {
        if (contract == null) {
            return null;
        }
        return ContractResponseDTO.builder()
                .id(contract.getId())
                .mortgageId(contract.getMortgage().getId())
                .contractNumber(contract.getContractNumber())
                .version(contract.getVersion())
                .status(contract.getStatus().toString())
                .s3Url(contract.getS3Url())
                .generatedBy(contract.getGeneratedBy().getEmail())
                .generatedAt(contract.getGeneratedAt())
                .signedAt(contract.getSignedAt())
                .borrowerSigned(contract.getBorrowerSignature() != null)
                .lenderSigned(contract.getLenderSignature() != null)
                .effectiveDate(contract.getEffectiveDate())
                .expiryDate(contract.getExpiryDate())
                .build();
    }
}

