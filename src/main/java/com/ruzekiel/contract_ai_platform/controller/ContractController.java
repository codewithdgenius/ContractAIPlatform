package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.dto.ContractSignDTO;
import com.ruzekiel.contract_ai_platform.entity.Contract;
import com.ruzekiel.contract_ai_platform.entity.Contract.ContractStatus;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for Contract Management
 */
@RestController
@RequestMapping("/api/v1/contracts")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ContractController {

    @Autowired
    private ContractService contractService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<Contract>> generateContract(
            @RequestParam Long mortgageId, @RequestParam Long generatedByUserId) {
        Contract contract = contractService.generateContract(mortgageId, generatedByUserId);
        if (contract == null) {
            throw new ResourceNotFoundException("Failed to generate contract");
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(contract, "Contract generated"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Contract>> getContractById(@PathVariable Long id) {
        Optional<Contract> contract = contractService.getContractById(id);
        if (!contract.isPresent()) {
            throw new ResourceNotFoundException("Contract not found: " + id);
        }
        return ResponseEntity.ok(ApiResponse.success(contract.get(), "Contract retrieved"));
    }

    @GetMapping("/mortgage/{mortgageId}")
    public ResponseEntity<ApiResponse<List<Contract>>> getContractsByMortgage(@PathVariable Long mortgageId) {
        List<Contract> contracts = contractService.getContractsByMortgageId(mortgageId);
        return ResponseEntity.ok(ApiResponse.success(contracts, "Contracts retrieved"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Contract>>> getAllContracts() {
        List<Contract> contracts = contractService.getAllContracts();
        return ResponseEntity.ok(ApiResponse.success(contracts, "All contracts retrieved"));
    }

    @PutMapping("/sign")
    public ResponseEntity<ApiResponse<Contract>> signContract(@RequestBody ContractSignDTO signDTO) {
        Contract contract = contractService.signContract(
            signDTO.getContractId(),
            signDTO.getBorrowerSignature(),
            signDTO.getLenderSignature()
        );
        if (contract == null) {
            throw new ResourceNotFoundException("Contract not found");
        }
        return ResponseEntity.ok(ApiResponse.success(contract, "Contract signed"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteContract(@PathVariable Long id) {
        Optional<Contract> contract = contractService.getContractById(id);
        if (!contract.isPresent()) {
            throw new ResourceNotFoundException("Contract not found: " + id);
        }
        contractService.deleteContract(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Contract deleted"));
    }
}

