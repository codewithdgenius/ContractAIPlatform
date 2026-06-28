package com.ruzekiel.contract_ai_platform.mapper;

import com.ruzekiel.contract_ai_platform.dto.PaymentResponseDTO;
import com.ruzekiel.contract_ai_platform.entity.Payment;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Payment and PaymentResponseDTO
 */
@Component
public class PaymentMapper {

    public PaymentResponseDTO toPaymentResponseDTO(Payment payment) {
        if (payment == null) {
            return null;
        }
        return PaymentResponseDTO.builder()
                .id(payment.getId())
                .mortgageId(payment.getMortgage().getId())
                .paymentNumber(payment.getPaymentNumber())
                .dueDate(payment.getDueDate())
                .paidDate(payment.getPaidDate())
                .principalAmount(payment.getPrincipalAmount())
                .interestAmount(payment.getInterestAmount())
                .totalPaymentAmount(payment.getTotalPaymentAmount())
                .lateFeeAmount(payment.getLateFeeAmount())
                .penaltyAmount(payment.getPenaltyAmount())
                .status(payment.getStatus().toString())
                .paymentMethod(payment.getPaymentMethod())
                .transactionReference(payment.getTransactionReference())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}

