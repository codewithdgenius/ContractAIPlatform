package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * DTO for Payment recording
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRecordDTO {
    private Long paymentId;
    private String paymentMethod;  // ONLINE, CHECK, BANK_TRANSFER, CASH
    private String transactionReference;
}

