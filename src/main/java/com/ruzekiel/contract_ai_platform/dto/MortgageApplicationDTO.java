package com.ruzekiel.contract_ai_platform.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MortgageApplicationDTO {
    @NotNull(message = "Borrower ID is required")
    private Long borrowerId;
    @NotBlank(message = "Property address is required")
    private String propertyAddress;
    @NotBlank(message = "Property city is required")
    private String propertyCity;
    @NotBlank(message = "Property state is required")
    private String propertyState;
    @NotBlank(message = "Property zip code is required")
    private String propertyZipCode;
    @NotNull @Positive(message = "Property value must be positive")
    private Double propertyValue;
    @NotNull @Positive(message = "Loan amount must be positive")
    private Double loanAmount;
    @NotNull @Positive(message = "Down payment must be positive")
    private Double downPaymentAmount;
    @NotNull @DecimalMin(value = "0.0") @DecimalMax(value = "15.0", message = "Interest rate must be between 0 and 15")
    private Double interestRate;
    @NotNull @Min(value = 60) @Max(value = 360, message = "Loan term must be between 60 and 360 months")
    private Integer loanTermMonths;
    @NotBlank(message = "Loan type is required")
    private String loanType;
}

