package com.ruzekiel.contract_ai_platform.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BorrowerDTO {
    private Long id;
    @NotBlank(message = "Full name is required")
    private String fullName;
    @NotBlank @Email(message = "Valid email is required")
    private String email;
    @NotBlank(message = "Phone number is required")
    private String phoneNumber;
    @NotBlank(message = "SSN is required")
    private String ssn;
    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;
    @NotBlank(message = "Address is required")
    private String address;
    @NotBlank(message = "City is required")
    private String city;
    @NotBlank(message = "State is required")
    private String state;
    @NotBlank(message = "Zip code is required")
    private String zipCode;
    @NotNull @Min(value = 300, message = "Credit score must be at least 300")
    @Max(value = 850, message = "Credit score cannot exceed 850")
    private Integer creditScore;
    @NotNull @Positive(message = "Monthly income must be positive")
    private Double monthlyIncome;
    private Double totalDebts;
    @NotBlank(message = "Employment status is required")
    private String employmentStatus;
    private String employerName;
    private Integer yearsOfEmployment;
}

