package com.ruzekiel.contract_ai_platform.repository;

import com.ruzekiel.contract_ai_platform.entity.Payment;
import com.ruzekiel.contract_ai_platform.entity.Payment.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

/**
 * Repository for Payment entity
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByMortgageId(Long mortgageId);
    List<Payment> findByStatus(PaymentStatus status);
    List<Payment> findByMortgageIdAndStatus(Long mortgageId, PaymentStatus status);
    List<Payment> findByDueDateBeforeAndStatusNot(LocalDate date, PaymentStatus status);
    List<Payment> findByMortgageIdOrderByDueDate(Long mortgageId);
}

