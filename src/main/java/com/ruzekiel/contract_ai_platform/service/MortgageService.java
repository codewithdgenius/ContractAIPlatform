package com.ruzekiel.contract_ai_platform.service;

import com.ruzekiel.contract_ai_platform.entity.Mortgage;
import com.ruzekiel.contract_ai_platform.entity.Mortgage.MortgageStatus;
import java.util.Optional;
import java.util.List;

/**
 * Service interface for Mortgage management
 */
public interface MortgageService {
    Mortgage createMortgage(Mortgage mortgage);
    Optional<Mortgage> getMortgageById(Long id);
    Optional<Mortgage> getMortgageByLoanNumber(String loanNumber);
    List<Mortgage> getMortgagesByBorrowerId(Long borrowerId);
    List<Mortgage> getMortgagesByStatus(MortgageStatus status);
    List<Mortgage> getAllMortgages();
    Mortgage updateMortgage(Mortgage mortgage);
    void deleteMortgage(Long id);
    Mortgage approveMortgage(Long mortgageId);
    Mortgage rejectMortgage(Long mortgageId);
}

