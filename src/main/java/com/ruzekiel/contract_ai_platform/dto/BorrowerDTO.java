package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

/**
 * DTO for Borrower creation and update
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BorrowerDTO {
    private Long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String ssn;
    private LocalDate dateOfBirth;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private Integer creditScore;
    private Double monthlyIncome;
    private Double totalDebts;
    private String employmentStatus;
    private String employerName;
    private Integer yearsOfEmployment;
}

