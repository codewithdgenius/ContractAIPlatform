package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for Payment response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponseDTO {
    private Long id;
    private Long mortgageId;
    private Integer paymentNumber;
    private LocalDate dueDate;
    private LocalDate paidDate;
    private Double principalAmount;
    private Double interestAmount;
    private Double totalPaymentAmount;
    private Double lateFeeAmount;
    private Double penaltyAmount;
    private String status;
    private String paymentMethod;
    private String transactionReference;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

