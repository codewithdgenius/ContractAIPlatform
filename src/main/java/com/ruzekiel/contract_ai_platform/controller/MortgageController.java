package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.dto.MortgageApplicationDTO;
import com.ruzekiel.contract_ai_platform.entity.Borrower;
import com.ruzekiel.contract_ai_platform.entity.Mortgage;
import com.ruzekiel.contract_ai_platform.exception.BusinessException;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.service.BorrowerService;
import com.ruzekiel.contract_ai_platform.service.MortgageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/mortgages")
public class MortgageController {

    @Autowired
    private MortgageService mortgageService;

    @Autowired
    private BorrowerService borrowerService;

    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<Mortgage>> applyForMortgage(@Valid @RequestBody MortgageApplicationDTO dto) {
        Optional<Borrower> borrower = borrowerService.getBorrowerById(dto.getBorrowerId());
        if (!borrower.isPresent()) {
            throw new ResourceNotFoundException("Borrower not found with ID: " + dto.getBorrowerId());
        }

        Mortgage mortgage = Mortgage.builder()
                .loanNumber("LN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT))
                .borrower(borrower.get())
                .propertyAddress(dto.getPropertyAddress())
                .propertyCity(dto.getPropertyCity())
                .propertyState(dto.getPropertyState())
                .propertyZipCode(dto.getPropertyZipCode())
                .propertyValue(dto.getPropertyValue())
                .loanAmount(dto.getLoanAmount())
                .downPaymentAmount(dto.getDownPaymentAmount())
                .interestRate(dto.getInterestRate())
                .loanTermMonths(dto.getLoanTermMonths())
                .loanType(dto.getLoanType())
                .status(Mortgage.MortgageStatus.PENDING)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(mortgageService.createMortgage(mortgage), "Mortgage application submitted"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Mortgage>> getMortgageById(@PathVariable Long id) {
        return mortgageService.getMortgageById(id)
                .map(m -> ResponseEntity.ok(ApiResponse.success(m, "Mortgage retrieved successfully")))
                .orElseThrow(() -> new ResourceNotFoundException("Mortgage not found with ID: " + id));
    }

    @GetMapping("/borrower/{borrowerId}")
    public ResponseEntity<ApiResponse<List<Mortgage>>> getMortgagesByBorrower(@PathVariable Long borrowerId) {
        return ResponseEntity.ok(ApiResponse.success(
                mortgageService.getMortgagesByBorrowerId(borrowerId), "Mortgages retrieved successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<Mortgage>>> getAllMortgages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<Mortgage> all = mortgageService.getAllMortgages();
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), all.size());
        return ResponseEntity.ok(ApiResponse.success(
                new PageImpl<>(all.subList(start, end), pageable, all.size()), "Mortgages retrieved successfully"));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<Mortgage>> approveMortgage(@PathVariable Long id) {
        mortgageService.getMortgageById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mortgage not found with ID: " + id));
        Mortgage approved = mortgageService.approveMortgage(id);
        if (approved == null) throw new BusinessException("Failed to approve mortgage");
        return ResponseEntity.ok(ApiResponse.success(approved, "Mortgage approved successfully"));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<Mortgage>> rejectMortgage(@PathVariable Long id) {
        mortgageService.getMortgageById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mortgage not found with ID: " + id));
        Mortgage rejected = mortgageService.rejectMortgage(id);
        if (rejected == null) throw new BusinessException("Failed to reject mortgage");
        return ResponseEntity.ok(ApiResponse.success(rejected, "Mortgage rejected successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteMortgage(@PathVariable Long id) {
        mortgageService.getMortgageById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mortgage not found with ID: " + id));
        mortgageService.deleteMortgage(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Mortgage deleted successfully"));
    }
}
