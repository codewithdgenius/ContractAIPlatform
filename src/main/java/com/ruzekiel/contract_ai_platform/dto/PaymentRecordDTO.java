package com.ruzekiel.contract_ai_platform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRecordDTO {
    @NotBlank(message = "Payment method is required")
    private String paymentMethod;
    @NotBlank(message = "Transaction reference is required")
    private String transactionReference;
}

