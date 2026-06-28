package com.ruzekiel.contract_ai_platform.service.impl;

import com.ruzekiel.contract_ai_platform.entity.Payment;
import com.ruzekiel.contract_ai_platform.entity.Payment.PaymentStatus;
import com.ruzekiel.contract_ai_platform.entity.Mortgage;
import com.ruzekiel.contract_ai_platform.repository.PaymentRepository;
import com.ruzekiel.contract_ai_platform.repository.MortgageRepository;
import com.ruzekiel.contract_ai_platform.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service implementation for Payment management
 */
@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private MortgageRepository mortgageRepository;

    @Override
    public Payment createPayment(Payment payment) {
        return paymentRepository.save(payment);
    }

    @Override
    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }

    @Override
    public List<Payment> getPaymentsByMortgageId(Long mortgageId) {
        return paymentRepository.findByMortgageId(mortgageId);
    }

    @Override
    public List<Payment> getPaymentsByStatus(PaymentStatus status) {
        return paymentRepository.findByStatus(status);
    }

    @Override
    public List<Payment> getOverduePayments() {
        return paymentRepository.findByDueDateBeforeAndStatusNot(LocalDate.now(), PaymentStatus.PAID);
    }

    @Override
    public List<Payment> getPaymentSchedule(Long mortgageId) {
        return paymentRepository.findByMortgageIdOrderByDueDate(mortgageId);
    }

    @Override
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Override
    public Payment recordPayment(Long paymentId, String paymentMethod, String transactionRef) {
        Optional<Payment> payment = paymentRepository.findById(paymentId);
        if (payment.isPresent()) {
            Payment p = payment.get();
            p.setStatus(PaymentStatus.PAID);
            p.setPaidDate(LocalDate.now());
            p.setPaymentMethod(paymentMethod);
            p.setTransactionReference(transactionRef);
            return paymentRepository.save(p);
        }
        return null;
    }

    @Override
    public Payment markPaymentAsOverdue(Long paymentId) {
        Optional<Payment> payment = paymentRepository.findById(paymentId);
        if (payment.isPresent()) {
            Payment p = payment.get();
            if (p.getStatus() != PaymentStatus.PAID) {
                p.setStatus(PaymentStatus.OVERDUE);
                return paymentRepository.save(p);
            }
        }
        return null;
    }

    @Override
    public void generatePaymentSchedule(Long mortgageId) {
        Optional<Mortgage> mortgage = mortgageRepository.findById(mortgageId);
        if (mortgage.isPresent()) {
            Mortgage m = mortgage.get();
            Double monthlyPayment = calculateMonthlyPayment(m.getLoanAmount(), 
                                                           m.getInterestRate(), 
                                                           m.getLoanTermMonths());
            
            LocalDate dueDate = LocalDate.now().plusMonths(1);
            Double principalPerMonth = m.getLoanAmount() / m.getLoanTermMonths();
            
            for (int i = 1; i <= m.getLoanTermMonths(); i++) {
                Double interestAmount = (m.getLoanAmount() - (principalPerMonth * (i - 1))) * 
                                       (m.getInterestRate() / 100 / 12);
                
                Payment payment = Payment.builder()
                        .mortgage(m)
                        .paymentNumber(i)
                        .dueDate(dueDate)
                        .principalAmount(principalPerMonth)
                        .interestAmount(interestAmount)
                        .totalPaymentAmount(principalPerMonth + interestAmount)
                        .status(PaymentStatus.SCHEDULED)
                        .build();
                
                paymentRepository.save(payment);
                dueDate = dueDate.plusMonths(1);
            }
        }
    }

    @Override
    public void deletePayment(Long id) {
        paymentRepository.deleteById(id);
    }

    @Override
    public Double calculateTotalAmountPaid(Long mortgageId) {
        List<Payment> payments = paymentRepository.findByMortgageIdAndStatus(mortgageId, PaymentStatus.PAID);
        return payments.stream().mapToDouble(Payment::getTotalPaymentAmount).sum();
    }

    @Override
    public Double calculateRemainingBalance(Long mortgageId) {
        Optional<Mortgage> mortgage = mortgageRepository.findById(mortgageId);
        if (mortgage.isPresent()) {
            Double totalAmount = mortgage.get().getLoanAmount();
            Double paidAmount = calculateTotalAmountPaid(mortgageId);
            return totalAmount - paidAmount;
        }
        return 0.0;
    }

    private Double calculateMonthlyPayment(Double principal, Double annualRate, Integer months) {
        Double monthlyRate = annualRate / 100 / 12;
        if (monthlyRate == 0) {
            return principal / months;
        }
        return (principal * monthlyRate * Math.pow(1 + monthlyRate, months)) / 
               (Math.pow(1 + monthlyRate, months) - 1);
    }
}

