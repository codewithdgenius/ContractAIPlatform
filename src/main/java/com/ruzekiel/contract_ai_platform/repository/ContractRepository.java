package com.ruzekiel.contract_ai_platform.repository;

import com.ruzekiel.contract_ai_platform.entity.Contract;
import com.ruzekiel.contract_ai_platform.entity.Contract.ContractStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Contract entity
 */
@Repository
public interface ContractRepository extends JpaRepository<Contract, Long> {
    Optional<Contract> findByContractNumber(String contractNumber);
    List<Contract> findByMortgageId(Long mortgageId);
    List<Contract> findByStatus(ContractStatus status);
    List<Contract> findByMortgageIdOrderByVersionDesc(Long mortgageId);
}

