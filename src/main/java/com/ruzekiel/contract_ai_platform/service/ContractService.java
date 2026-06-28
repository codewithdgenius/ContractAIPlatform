package com.ruzekiel.contract_ai_platform.service;

import com.ruzekiel.contract_ai_platform.entity.Contract;
import com.ruzekiel.contract_ai_platform.entity.Contract.ContractStatus;
import java.util.Optional;
import java.util.List;

/**
 * Service interface for Contract management
 */
public interface ContractService {
    Contract generateContract(Long mortgageId, Long generatedByUserId);
    Optional<Contract> getContractById(Long id);
    Optional<Contract> getContractByNumber(String contractNumber);
    List<Contract> getContractsByMortgageId(Long mortgageId);
    List<Contract> getContractsByStatus(ContractStatus status);
    List<Contract> getAllContracts();
    Contract updateContract(Contract contract);
    void deleteContract(Long id);
    Contract signContract(Long contractId, String borrowerSignature, String lenderSignature);
    Contract createNewVersion(Long mortgageId, Long generatedByUserId);
}

