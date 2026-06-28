package com.ruzekiel.contract_ai_platform.service.impl;

import com.ruzekiel.contract_ai_platform.entity.Mortgage;
import com.ruzekiel.contract_ai_platform.entity.Mortgage.MortgageStatus;
import com.ruzekiel.contract_ai_platform.repository.MortgageRepository;
import com.ruzekiel.contract_ai_platform.service.MortgageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

/**
 * Service implementation for Mortgage management
 */
@Service
public class MortgageServiceImpl implements MortgageService {

    @Autowired
    private MortgageRepository mortgageRepository;

    @Override
    public Mortgage createMortgage(Mortgage mortgage) {
        return mortgageRepository.save(mortgage);
    }

    @Override
    public Optional<Mortgage> getMortgageById(Long id) {
        return mortgageRepository.findById(id);
    }

    @Override
    public Optional<Mortgage> getMortgageByLoanNumber(String loanNumber) {
        return mortgageRepository.findByLoanNumber(loanNumber);
    }

    @Override
    public List<Mortgage> getMortgagesByBorrowerId(Long borrowerId) {
        return mortgageRepository.findByBorrowerId(borrowerId);
    }

    @Override
    public List<Mortgage> getMortgagesByStatus(MortgageStatus status) {
        return mortgageRepository.findByStatus(status);
    }

    @Override
    public List<Mortgage> getAllMortgages() {
        return mortgageRepository.findAll();
    }

    @Override
    public Mortgage updateMortgage(Mortgage mortgage) {
        return mortgageRepository.save(mortgage);
    }

    @Override
    public void deleteMortgage(Long id) {
        mortgageRepository.deleteById(id);
    }

    @Override
    public Mortgage approveMortgage(Long mortgageId) {
        Optional<Mortgage> mortgage = mortgageRepository.findById(mortgageId);
        if (mortgage.isPresent()) {
            Mortgage m = mortgage.get();
            m.setStatus(MortgageStatus.APPROVED);
            m.setApprovedAt(LocalDateTime.now());
            return mortgageRepository.save(m);
        }
        return null;
    }

    @Override
    public Mortgage rejectMortgage(Long mortgageId) {
        Optional<Mortgage> mortgage = mortgageRepository.findById(mortgageId);
        if (mortgage.isPresent()) {
            Mortgage m = mortgage.get();
            m.setStatus(MortgageStatus.REJECTED);
            return mortgageRepository.save(m);
        }
        return null;
    }
}

