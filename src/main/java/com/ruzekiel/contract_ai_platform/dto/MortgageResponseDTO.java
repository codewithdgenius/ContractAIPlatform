package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * DTO for Mortgage response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MortgageResponseDTO {
    private Long id;
    private String loanNumber;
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
    private String loanType;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime approvedAt;
    private LocalDateTime closedAt;
}

