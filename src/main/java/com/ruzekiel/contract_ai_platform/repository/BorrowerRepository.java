package com.ruzekiel.contract_ai_platform.repository;

import com.ruzekiel.contract_ai_platform.entity.Borrower;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository for Borrower entity
 */
@Repository
public interface BorrowerRepository extends JpaRepository<Borrower, Long> {
    Optional<Borrower> findByEmail(String email);
    Optional<Borrower> findBySsn(String ssn);
    Boolean existsByEmail(String email);
}

