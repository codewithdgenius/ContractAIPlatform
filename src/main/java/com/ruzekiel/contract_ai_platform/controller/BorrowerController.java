package com.ruzekiel.contract_ai_platform.controller;

import com.ruzekiel.contract_ai_platform.dto.ApiResponse;
import com.ruzekiel.contract_ai_platform.dto.BorrowerDTO;
import com.ruzekiel.contract_ai_platform.entity.Borrower;
import com.ruzekiel.contract_ai_platform.exception.BusinessException;
import com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException;
import com.ruzekiel.contract_ai_platform.service.BorrowerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for Borrower Management
 */
@RestController
@RequestMapping("/api/v1/borrowers")
@CrossOrigin(origins = "*", maxAge = 3600)
public class BorrowerController {

    @Autowired
    private BorrowerService borrowerService;

    /**
     * Create a new borrower
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Borrower>> createBorrower(@RequestBody BorrowerDTO borrowerDTO) {
        if (borrowerService.borrowerExists(borrowerDTO.getEmail())) {
            throw new BusinessException("Borrower with email already exists: " + borrowerDTO.getEmail());
        }

        Borrower borrower = Borrower.builder()
                .fullName(borrowerDTO.getFullName())
                .email(borrowerDTO.getEmail())
                .phoneNumber(borrowerDTO.getPhoneNumber())
                .ssn(borrowerDTO.getSsn())
                .dateOfBirth(borrowerDTO.getDateOfBirth())
                .address(borrowerDTO.getAddress())
                .city(borrowerDTO.getCity())
                .state(borrowerDTO.getState())
                .zipCode(borrowerDTO.getZipCode())
                .creditScore(borrowerDTO.getCreditScore())
                .monthlyIncome(borrowerDTO.getMonthlyIncome())
                .totalDebts(borrowerDTO.getTotalDebts())
                .employmentStatus(borrowerDTO.getEmploymentStatus())
                .employerName(borrowerDTO.getEmployerName())
                .yearsOfEmployment(borrowerDTO.getYearsOfEmployment())
                .build();

        Borrower createdBorrower = borrowerService.createBorrower(borrower);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(createdBorrower, "Borrower created successfully"));
    }

    /**
     * Get borrower by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Borrower>> getBorrowerById(@PathVariable Long id) {
        Optional<Borrower> borrower = borrowerService.getBorrowerById(id);
        if (!borrower.isPresent()) {
            throw new ResourceNotFoundException("Borrower not found with ID: " + id);
        }
        return ResponseEntity.ok(ApiResponse.success(borrower.get(), "Borrower retrieved successfully"));
    }

    /**
     * Get borrower by email
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponse<Borrower>> getBorrowerByEmail(@PathVariable String email) {
        Optional<Borrower> borrower = borrowerService.getBorrowerByEmail(email);
        if (!borrower.isPresent()) {
            throw new ResourceNotFoundException("Borrower not found with email: " + email);
        }
        return ResponseEntity.ok(ApiResponse.success(borrower.get(), "Borrower retrieved successfully"));
    }

    /**
     * Get all borrowers
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Borrower>>> getAllBorrowers() {
        List<Borrower> borrowers = borrowerService.getAllBorrowers();
        return ResponseEntity.ok(ApiResponse.success(borrowers, "All borrowers retrieved successfully"));
    }

    /**
     * Update borrower
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Borrower>> updateBorrower(@PathVariable Long id, 
                                                                  @RequestBody BorrowerDTO borrowerDTO) {
        Optional<Borrower> existingBorrower = borrowerService.getBorrowerById(id);
        if (!existingBorrower.isPresent()) {
            throw new ResourceNotFoundException("Borrower not found with ID: " + id);
        }

        Borrower borrower = existingBorrower.get();
        borrower.setFullName(borrowerDTO.getFullName());
        borrower.setPhoneNumber(borrowerDTO.getPhoneNumber());
        borrower.setAddress(borrowerDTO.getAddress());
        borrower.setCity(borrowerDTO.getCity());
        borrower.setState(borrowerDTO.getState());
        borrower.setZipCode(borrowerDTO.getZipCode());
        borrower.setCreditScore(borrowerDTO.getCreditScore());
        borrower.setMonthlyIncome(borrowerDTO.getMonthlyIncome());
        borrower.setTotalDebts(borrowerDTO.getTotalDebts());
        borrower.setEmploymentStatus(borrowerDTO.getEmploymentStatus());
        borrower.setEmployerName(borrowerDTO.getEmployerName());
        borrower.setYearsOfEmployment(borrowerDTO.getYearsOfEmployment());

        Borrower updatedBorrower = borrowerService.updateBorrower(borrower);
        return ResponseEntity.ok(ApiResponse.success(updatedBorrower, "Borrower updated successfully"));
    }

    /**
     * Delete borrower
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteBorrower(@PathVariable Long id) {
        Optional<Borrower> borrower = borrowerService.getBorrowerById(id);
        if (!borrower.isPresent()) {
            throw new ResourceNotFoundException("Borrower not found with ID: " + id);
        }
        borrowerService.deleteBorrower(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Borrower deleted successfully"));
    }
}

