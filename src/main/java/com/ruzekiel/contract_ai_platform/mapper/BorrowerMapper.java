package com.ruzekiel.contract_ai_platform.mapper;

import com.ruzekiel.contract_ai_platform.dto.BorrowerDTO;
import com.ruzekiel.contract_ai_platform.entity.Borrower;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between Borrower and BorrowerDTO
 */
@Component
public class BorrowerMapper {

    public BorrowerDTO toBorrowerDTO(Borrower borrower) {
        if (borrower == null) {
            return null;
        }
        return BorrowerDTO.builder()
                .id(borrower.getId())
                .fullName(borrower.getFullName())
                .email(borrower.getEmail())
                .phoneNumber(borrower.getPhoneNumber())
                .ssn(borrower.getSsn())
                .dateOfBirth(borrower.getDateOfBirth())
                .address(borrower.getAddress())
                .city(borrower.getCity())
                .state(borrower.getState())
                .zipCode(borrower.getZipCode())
                .creditScore(borrower.getCreditScore())
                .monthlyIncome(borrower.getMonthlyIncome())
                .totalDebts(borrower.getTotalDebts())
                .employmentStatus(borrower.getEmploymentStatus())
                .employerName(borrower.getEmployerName())
                .yearsOfEmployment(borrower.getYearsOfEmployment())
                .build();
    }

    public Borrower toBorrower(BorrowerDTO borrowerDTO) {
        if (borrowerDTO == null) {
            return null;
        }
        return Borrower.builder()
                .id(borrowerDTO.getId())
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
    }
}

