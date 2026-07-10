package com.ruzekiel.contract_ai_platform.service.impl;

import com.ruzekiel.contract_ai_platform.entity.Contract;
import com.ruzekiel.contract_ai_platform.entity.Contract.ContractStatus;
import com.ruzekiel.contract_ai_platform.entity.Mortgage;
import com.ruzekiel.contract_ai_platform.entity.User;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.repository.ContractRepository;
import com.ruzekiel.contract_ai_platform.repository.MortgageRepository;
import com.ruzekiel.contract_ai_platform.repository.UserRepository;
import com.ruzekiel.contract_ai_platform.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.List;
import java.util.UUID;

/**
 * Service implementation for Contract management
 */
@Service
public class ContractServiceImpl implements ContractService {

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private MortgageRepository mortgageRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Contract generateContract(Long mortgageId, Long generatedByUserId) {
        Mortgage m = mortgageRepository.findById(mortgageId)
                .orElseThrow(() -> new ResourceNotFoundException("Mortgage not found: " + mortgageId));
        User user = userRepository.findById(generatedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + generatedByUserId));

        LocalDate effectiveDate = LocalDate.now();
        LocalDate expiryDate = effectiveDate.plusMonths(m.getLoanTermMonths());

        Contract contract = Contract.builder()
                .mortgage(m)
                .contractNumber("CNT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT))
                .status(ContractStatus.GENERATED)
                .contractContent(buildContractContent(m))
                .generatedBy(user)
                .effectiveDate(effectiveDate)
                .expiryDate(expiryDate)
                .build();
        return contractRepository.save(contract);
    }

    @Override
    public Optional<Contract> getContractById(Long id) {
        return contractRepository.findById(id);
    }

    @Override
    public Optional<Contract> getContractByNumber(String contractNumber) {
        return contractRepository.findByContractNumber(contractNumber);
    }

    @Override
    public List<Contract> getContractsByMortgageId(Long mortgageId) {
        return contractRepository.findByMortgageId(mortgageId);
    }

    @Override
    public List<Contract> getContractsByStatus(ContractStatus status) {
        return contractRepository.findByStatus(status);
    }

    @Override
    public List<Contract> getAllContracts() {
        return contractRepository.findAll();
    }

    @Override
    public Contract updateContract(Contract contract) {
        return contractRepository.save(contract);
    }

    @Override
    public void deleteContract(Long id) {
        contractRepository.deleteById(id);
    }

    @Override
    public Contract signContract(Long contractId, String borrowerSignature, String lenderSignature) {
        Optional<Contract> contract = contractRepository.findById(contractId);
        if (contract.isPresent()) {
            Contract c = contract.get();
            c.setBorrowerSignature(borrowerSignature);
            c.setLenderSignature(lenderSignature);
            c.setStatus(ContractStatus.SIGNED);
            c.setSignedAt(LocalDateTime.now());
            return contractRepository.save(c);
        }
        return null;
    }

    @Override
    public Contract createNewVersion(Long mortgageId, Long generatedByUserId) {
        List<Contract> contracts = contractRepository.findByMortgageIdOrderByVersionDesc(mortgageId);
        Integer newVersion = contracts.isEmpty() ? 1 : contracts.get(0).getVersion() + 1;

        Mortgage m = mortgageRepository.findById(mortgageId)
                .orElseThrow(() -> new ResourceNotFoundException("Mortgage not found: " + mortgageId));
        User user = userRepository.findById(generatedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + generatedByUserId));

        LocalDate effectiveDate = LocalDate.now();
        LocalDate expiryDate = effectiveDate.plusMonths(m.getLoanTermMonths());

        Contract contract = Contract.builder()
                .mortgage(m)
                .contractNumber("CNT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT))
                .version(newVersion)
                .status(ContractStatus.GENERATED)
                .contractContent(buildContractContent(m))
                .generatedBy(user)
                .effectiveDate(effectiveDate)
                .expiryDate(expiryDate)
                .build();
        return contractRepository.save(contract);
    }

    private String buildContractContent(Mortgage m) {
        return String.format(
                "MORTGAGE LOAN CONTRACT\n" +
                        "======================\n\n" +
                        "Loan Number       : %s\n" +
                        "Borrower          : %s\n" +
                        "Property Address  : %s, %s, %s %s\n" +
                        "Property Value    : $%,.2f\n\n" +
                        "LOAN TERMS\n" +
                        "----------\n" +
                        "Loan Amount       : $%,.2f\n" +
                        "Down Payment      : $%,.2f\n" +
                        "Interest Rate     : %.2f%%\n" +
                        "Loan Term         : %d months\n" +
                        "Loan Type         : %s\n\n" +
                        "OBLIGATIONS\n" +
                        "-----------\n" +
                        "1. Borrower agrees to repay the full loan amount with interest over the agreed term.\n" +
                        "2. Payments are due on the first day of each month.\n" +
                        "3. Late payments may incur a penalty fee as defined by the lender.\n" +
                        "4. Borrower must maintain property insurance throughout the loan term.\n" +
                        "5. Borrower must notify lender of any change in property ownership.\n\n" +
                        "TERMINATION\n" +
                        "-----------\n" +
                        "Either party may terminate this contract with 30 days written notice.\n" +
                        "Early repayment is permitted without penalty.\n\n" +
                        "Generated on: %s\n",
                m.getLoanNumber(),
                m.getBorrower().getFullName(),
                m.getPropertyAddress(), m.getPropertyCity(), m.getPropertyState(), m.getPropertyZipCode(),
                m.getPropertyValue(),
                m.getLoanAmount(),
                m.getDownPaymentAmount(),
                m.getInterestRate(),
                m.getLoanTermMonths(),
                m.getLoanType(),
                LocalDate.now()
        );
    }
}

