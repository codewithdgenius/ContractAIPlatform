package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for Mortgage application submission
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MortgageApplicationDTO {
    private Long borrowerId;
    private String propertyAddress;
    private String propertyCity;
    private String propertyState;
    private String propertyZipCode;
    private Double propertyValue;
    private Double loanAmount;
    private Double downPaymentAmount;
    private Double interestRate;
    private Integer loanTermMonths;
    private String loanType;  // FIXED, VARIABLE, HYBRID
}

