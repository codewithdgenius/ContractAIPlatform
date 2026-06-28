package com.ruzekiel.contract_ai_platform.service;

import com.ruzekiel.contract_ai_platform.entity.Borrower;
import java.util.Optional;
import java.util.List;

/**
 * Service interface for Borrower management
 */
public interface BorrowerService {
    Borrower createBorrower(Borrower borrower);
    Optional<Borrower> getBorrowerById(Long id);
    Optional<Borrower> getBorrowerByEmail(String email);
    Optional<Borrower> getBorrowerBySsn(String ssn);
    List<Borrower> getAllBorrowers();
    Borrower updateBorrower(Borrower borrower);
    void deleteBorrower(Long id);
    Boolean borrowerExists(String email);
}

