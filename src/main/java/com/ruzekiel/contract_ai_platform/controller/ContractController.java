package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.dto.ContractSignDTO;
import com.ruzekiel.contract_ai_platform.entity.Contract;
import com.ruzekiel.contract_ai_platform.exception.BusinessException;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.service.ContractService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/contracts")
public class ContractController {

    @Autowired
    private ContractService contractService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<Contract>> generateContract(
            @RequestParam Long mortgageId, @RequestParam Long generatedByUserId) {
        Contract contract = contractService.generateContract(mortgageId, generatedByUserId);
        if (contract == null) throw new BusinessException("Failed to generate contract. Check mortgage and user IDs.");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(contract, "Contract generated successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Contract>> getContractById(@PathVariable Long id) {
        return contractService.getContractById(id)
                .map(c -> ResponseEntity.ok(ApiResponse.success(c, "Contract retrieved")))
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + id));
    }

    @GetMapping("/mortgage/{mortgageId}")
    public ResponseEntity<ApiResponse<List<Contract>>> getContractsByMortgage(@PathVariable Long mortgageId) {
        return ResponseEntity.ok(ApiResponse.success(
                contractService.getContractsByMortgageId(mortgageId), "Contracts retrieved"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Contract>>> getAllContracts() {
        return ResponseEntity.ok(ApiResponse.success(contractService.getAllContracts(), "Contracts retrieved"));
    }

    @PutMapping("/sign")
    public ResponseEntity<ApiResponse<Contract>> signContract(@Valid @RequestBody ContractSignDTO signDTO) {
        contractService.getContractById(signDTO.getContractId())
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + signDTO.getContractId()));
        Contract contract = contractService.signContract(
                signDTO.getContractId(), signDTO.getBorrowerSignature(), signDTO.getLenderSignature());
        if (contract == null) throw new BusinessException("Failed to sign contract");
        return ResponseEntity.ok(ApiResponse.success(contract, "Contract signed successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteContract(@PathVariable Long id) {
        contractService.getContractById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + id));
        contractService.deleteContract(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Contract deleted successfully"));
    }
}
