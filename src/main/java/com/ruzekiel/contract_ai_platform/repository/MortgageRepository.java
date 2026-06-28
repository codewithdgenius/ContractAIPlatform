package com.ruzekiel.contract_ai_platform.repository;

import com.ruzekiel.contract_ai_platform.entity.Mortgage;
import com.ruzekiel.contract_ai_platform.entity.Mortgage.MortgageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Mortgage entity
 */
@Repository
public interface MortgageRepository extends JpaRepository<Mortgage, Long> {
    Optional<Mortgage> findByLoanNumber(String loanNumber);
    List<Mortgage> findByBorrowerId(Long borrowerId);
    List<Mortgage> findByStatus(MortgageStatus status);
    Boolean existsByLoanNumber(String loanNumber);
}

