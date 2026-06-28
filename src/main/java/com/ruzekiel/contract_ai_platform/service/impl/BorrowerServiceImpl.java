package com.ruzekiel.contract_ai_platform.service.impl;

import com.ruzekiel.contract_ai_platform.entity.Borrower;
import com.ruzekiel.contract_ai_platform.repository.BorrowerRepository;
import com.ruzekiel.contract_ai_platform.service.BorrowerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.List;

/**
 * Service implementation for Borrower management
 */
@Service
public class BorrowerServiceImpl implements BorrowerService {

    @Autowired
    private BorrowerRepository borrowerRepository;

    @Override
    public Borrower createBorrower(Borrower borrower) {
        return borrowerRepository.save(borrower);
    }

    @Override
    public Optional<Borrower> getBorrowerById(Long id) {
        return borrowerRepository.findById(id);
    }

    @Override
    public Optional<Borrower> getBorrowerByEmail(String email) {
        return borrowerRepository.findByEmail(email);
    }

    @Override
    public Optional<Borrower> getBorrowerBySsn(String ssn) {
        return borrowerRepository.findBySsn(ssn);
    }

    @Override
    public List<Borrower> getAllBorrowers() {
        return borrowerRepository.findAll();
    }

    @Override
    public Borrower updateBorrower(Borrower borrower) {
        return borrowerRepository.save(borrower);
    }

    @Override
    public void deleteBorrower(Long id) {
        borrowerRepository.deleteById(id);
    }

    @Override
    public Boolean borrowerExists(String email) {
        return borrowerRepository.existsByEmail(email);
    }
}

