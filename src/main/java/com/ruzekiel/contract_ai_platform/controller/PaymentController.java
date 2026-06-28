package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.dto.PaymentRecordDTO;
import com.ruzekiel.contract_ai_platform.entity.Payment;
import com.ruzekiel.contract_ai_platform.exception.BusinessException;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.service.MortgageService;
import com.ruzekiel.contract_ai_platform.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private MortgageService mortgageService;

    @PostMapping("/mortgage/{mortgageId}/generate-schedule")
    public ResponseEntity<ApiResponse<?>> generatePaymentSchedule(@PathVariable Long mortgageId) {
        mortgageService.getMortgageById(mortgageId)
                .orElseThrow(() -> new ResourceNotFoundException("Mortgage not found: " + mortgageId));
        paymentService.generatePaymentSchedule(mortgageId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(null, "Payment schedule generated successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Payment>> getPaymentById(@PathVariable Long id) {
        return paymentService.getPaymentById(id)
                .map(p -> ResponseEntity.ok(ApiResponse.success(p, "Payment retrieved")))
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + id));
    }

    @GetMapping("/mortgage/{mortgageId}")
    public ResponseEntity<ApiResponse<List<Payment>>> getPaymentsByMortgage(@PathVariable Long mortgageId) {
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.getPaymentsByMortgageId(mortgageId), "Payments retrieved"));
    }

    @GetMapping("/mortgage/{mortgageId}/schedule")
    public ResponseEntity<ApiResponse<List<Payment>>> getPaymentSchedule(@PathVariable Long mortgageId) {
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.getPaymentSchedule(mortgageId), "Payment schedule retrieved"));
    }

    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<List<Payment>>> getOverduePayments() {
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.getOverduePayments(), "Overdue payments retrieved"));
    }

    @PutMapping("/{id}/record")
    public ResponseEntity<ApiResponse<Payment>> recordPayment(
            @PathVariable Long id, @Valid @RequestBody PaymentRecordDTO recordDTO) {
        paymentService.getPaymentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + id));
        Payment payment = paymentService.recordPayment(id, recordDTO.getPaymentMethod(),
                recordDTO.getTransactionReference());
        if (payment == null) throw new BusinessException("Failed to record payment");
        return ResponseEntity.ok(ApiResponse.success(payment, "Payment recorded successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deletePayment(@PathVariable Long id) {
        paymentService.getPaymentById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + id));
        paymentService.deletePayment(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Payment deleted successfully"));
    }
}
