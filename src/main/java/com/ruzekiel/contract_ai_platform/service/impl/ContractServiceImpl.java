package com.ruzekiel.contract_ai_platform.service.impl;

import com.ruzekiel.contract_ai_platform.entity.Contract;
import com.ruzekiel.contract_ai_platform.entity.Contract.ContractStatus;
import com.ruzekiel.contract_ai_platform.entity.Mortgage;
import com.ruzekiel.contract_ai_platform.entity.User;
import com.ruzekiel.contract_ai_platform.repository.ContractRepository;
import com.ruzekiel.contract_ai_platform.repository.MortgageRepository;
import com.ruzekiel.contract_ai_platform.repository.UserRepository;
import com.ruzekiel.contract_ai_platform.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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
        Optional<Mortgage> mortgage = mortgageRepository.findById(mortgageId);
        Optional<User> user = userRepository.findById(generatedByUserId);
        
        if (mortgage.isPresent() && user.isPresent()) {
            Contract contract = Contract.builder()
                    .mortgage(mortgage.get())
                    .contractNumber("CNT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT))
                    .status(ContractStatus.GENERATED)
                    .contractContent("")
                    .generatedBy(user.get())
                    .build();
            return contractRepository.save(contract);
        }
        throw new com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException(
                "Mortgage or User not found. mortgageId=" + mortgageId + ", userId=" + generatedByUserId);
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
        
        Optional<Mortgage> mortgage = mortgageRepository.findById(mortgageId);
        Optional<User> user = userRepository.findById(generatedByUserId);
        
        if (mortgage.isPresent() && user.isPresent()) {
            Contract contract = Contract.builder()
                    .mortgage(mortgage.get())
                    .contractNumber("CNT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT))
                    .version(newVersion)
                    .status(ContractStatus.GENERATED)
                    .contractContent("")
                    .generatedBy(user.get())
                    .build();
            return contractRepository.save(contract);
        }
        throw new com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException(
                "Mortgage or User not found. mortgageId=" + mortgageId + ", userId=" + generatedByUserId);
    }
}

