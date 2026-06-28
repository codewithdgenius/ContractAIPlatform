package com.ruzekiel.contract_ai_platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractSignDTO {
    @NotNull(message = "Contract ID is required")
    private Long contractId;
    @NotBlank(message = "Borrower signature is required")
    private String borrowerSignature;
    @NotBlank(message = "Lender signature is required")
    private String lenderSignature;
}

