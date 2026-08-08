package com.ledgerline.underwriting.repository;

import com.ledgerline.underwriting.model.Customer;
import com.ledgerline.underwriting.model.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    List<LoanApplication> findByCustomerOrderByCreatedAtDesc(Customer customer);
    List<LoanApplication> findAllByOrderByCreatedAtDesc();
    Optional<LoanApplication> findByApplicationCode(String applicationCode);
    long countByDecision(String decision);
}
