package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.dto.PaymentRecordDTO;
import com.ruzekiel.contract_ai_platform.entity.Payment;
import com.ruzekiel.contract_ai_platform.entity.Payment.PaymentStatus;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for Payment Management
 */
@RestController
@RequestMapping("/api/v1/payments")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping
    public ResponseEntity<ApiResponse<Payment>> createPayment(@RequestBody Payment payment) {
        Payment createdPayment = paymentService.createPayment(payment);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(createdPayment, "Payment created"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Payment>> getPaymentById(@PathVariable Long id) {
        Optional<Payment> payment = paymentService.getPaymentById(id);
        if (!payment.isPresent()) {
            throw new ResourceNotFoundException("Payment not found: " + id);
        }
        return ResponseEntity.ok(ApiResponse.success(payment.get(), "Payment retrieved"));
    }

    @GetMapping("/mortgage/{mortgageId}")
    public ResponseEntity<ApiResponse<List<Payment>>> getPaymentsByMortgage(@PathVariable Long mortgageId) {
        List<Payment> payments = paymentService.getPaymentsByMortgageId(mortgageId);
        return ResponseEntity.ok(ApiResponse.success(payments, "Payments retrieved"));
    }

    @GetMapping("/mortgage/{mortgageId}/schedule")
    public ResponseEntity<ApiResponse<List<Payment>>> getPaymentSchedule(@PathVariable Long mortgageId) {
        List<Payment> schedule = paymentService.getPaymentSchedule(mortgageId);
        return ResponseEntity.ok(ApiResponse.success(schedule, "Payment schedule retrieved"));
    }

    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<List<Payment>>> getOverduePayments() {
        List<Payment> overduePayments = paymentService.getOverduePayments();
        return ResponseEntity.ok(ApiResponse.success(overduePayments, "Overdue payments retrieved"));
    }

    @GetMapping()
    public ResponseEntity<ApiResponse<List<Payment>>> getAllPayments() {
        List<Payment> payments = paymentService.getAllPayments();
        return ResponseEntity.ok(ApiResponse.success(payments, "All payments retrieved"));
    }

    @PutMapping("/{id}/record")
    public ResponseEntity<ApiResponse<Payment>> recordPayment(
            @PathVariable Long id, @RequestBody PaymentRecordDTO recordDTO) {
        Payment payment = paymentService.recordPayment(id, recordDTO.getPaymentMethod(), 
                                                       recordDTO.getTransactionReference());
        if (payment == null) {
            throw new ResourceNotFoundException("Payment not found: " + id);
        }
        return ResponseEntity.ok(ApiResponse.success(payment, "Payment recorded"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deletePayment(@PathVariable Long id) {
        Optional<Payment> payment = paymentService.getPaymentById(id);
        if (!payment.isPresent()) {
            throw new ResourceNotFoundException("Payment not found: " + id);
        }
        return ResponseEntity.ok(ApiResponse.success(null, "Payment deleted"));
    }
}

