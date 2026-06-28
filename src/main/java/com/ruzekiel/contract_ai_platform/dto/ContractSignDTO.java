package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Contract signing
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractSignDTO {
    private Long contractId;
    private String borrowerSignature;
    private String lenderSignature;
}

