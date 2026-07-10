package com.ruzekiel.contract_ai_platform.service.impl;

import com.ruzekiel.contract_ai_platform.entity.Borrower;
import com.ruzekiel.contract_ai_platform.repository.BorrowerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowerServiceImplTest {

    @Mock private BorrowerRepository borrowerRepository;
    @InjectMocks private BorrowerServiceImpl borrowerService;

    private Borrower borrower;

    @BeforeEach
    void setUp() {
        borrower = Borrower.builder()
                .id(1L).fullName("John Doe").email("john@example.com")
                .phoneNumber("555-1234").ssn("123-45-6789")
                .dateOfBirth(LocalDate.of(1985, 5, 15))
                .address("123 Main St").city("Springfield").state("IL").zipCode("62701")
                .creditScore(720).monthlyIncome(5000.0).totalDebts(1000.0)
                .employmentStatus("EMPLOYED").employerName("ACME").yearsOfEmployment(5)
                .build();
    }

    @Test
    void createBorrower_savesAndReturns() {
        when(borrowerRepository.save(any())).thenReturn(borrower);
        Borrower result = borrowerService.createBorrower(borrower);
        assertThat(result.getEmail()).isEqualTo("john@example.com");
        verify(borrowerRepository).save(borrower);
    }

    @Test
    void getBorrowerById_found() {
        when(borrowerRepository.findById(1L)).thenReturn(Optional.of(borrower));
        Optional<Borrower> result = borrowerService.getBorrowerById(1L);
        assertThat(result).isPresent();
        assertThat(result.get().getFullName()).isEqualTo("John Doe");
    }

    @Test
    void getBorrowerById_notFound() {
        when(borrowerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(borrowerService.getBorrowerById(99L)).isEmpty();
    }

    @Test
    void getBorrowerByEmail_found() {
        when(borrowerRepository.findByEmail("john@example.com")).thenReturn(Optional.of(borrower));
        assertThat(borrowerService.getBorrowerByEmail("john@example.com")).isPresent();
    }

    @Test
    void getBorrowerBySsn_found() {
        when(borrowerRepository.findBySsn("123-45-6789")).thenReturn(Optional.of(borrower));
        assertThat(borrowerService.getBorrowerBySsn("123-45-6789")).isPresent();
    }

    @Test
    void getAllBorrowers_returnsList() {
        when(borrowerRepository.findAll()).thenReturn(List.of(borrower));
        assertThat(borrowerService.getAllBorrowers()).hasSize(1);
    }

    @Test
    void updateBorrower_savesAndReturns() {
        when(borrowerRepository.save(borrower)).thenReturn(borrower);
        assertThat(borrowerService.updateBorrower(borrower)).isEqualTo(borrower);
    }

    @Test
    void deleteBorrower_callsRepository() {
        borrowerService.deleteBorrower(1L);
        verify(borrowerRepository).deleteById(1L);
    }

    @Test
    void borrowerExists_returnsTrue() {
        when(borrowerRepository.existsByEmail("john@example.com")).thenReturn(true);
        assertThat(borrowerService.borrowerExists("john@example.com")).isTrue();
    }

    @Test
    void borrowerExists_returnsFalse() {
        when(borrowerRepository.existsByEmail("other@example.com")).thenReturn(false);
        assertThat(borrowerService.borrowerExists("other@example.com")).isFalse();
    }
}
