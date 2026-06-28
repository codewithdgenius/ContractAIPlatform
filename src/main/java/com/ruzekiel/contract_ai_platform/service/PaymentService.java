package com.ruzekiel.contract_ai_platform.service;

import com.ruzekiel.contract_ai_platform.entity.Payment;
import com.ruzekiel.contract_ai_platform.entity.Payment.PaymentStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Payment management
 */
public interface PaymentService {
    Payment createPayment(Payment payment);
    Optional<Payment> getPaymentById(Long id);
    List<Payment> getPaymentsByMortgageId(Long mortgageId);
    List<Payment> getPaymentsByStatus(PaymentStatus status);
    List<Payment> getOverduePayments();
    List<Payment> getPaymentSchedule(Long mortgageId);
    List<Payment> getAllPayments();
    Payment recordPayment(Long paymentId, String paymentMethod, String transactionRef);
    Payment markPaymentAsOverdue(Long paymentId);
    void generatePaymentSchedule(Long mortgageId);
    Double calculateTotalAmountPaid(Long mortgageId);
    Double calculateRemainingBalance(Long mortgageId);
    void deletePayment(Long id);
}

