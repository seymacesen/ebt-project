package com.ebt.ebt_backendd.domain.repository;

import com.ebt.ebt_backendd.domain.model.Company;
import com.ebt.ebt_backendd.domain.model.CompanyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByEmail(String email);

    boolean existsByEmail(String email);

    // Company type methods
    List<Company> findByCompanyType(CompanyType companyType);
    
    // Active/Inactive methods
    List<Company> findByIsActive(Boolean isActive);
    
    List<Company> findByIsActiveOrderByCreatedAtAsc(Boolean isActive);
    
    // Verification methods
    List<Company> findByIsVerified(Boolean isVerified);
    
    // Combined methods
    List<Company> findByCompanyTypeAndIsActive(CompanyType companyType, Boolean isActive);
    
    List<Company> findByCompanyTypeAndIsVerified(CompanyType companyType, Boolean isVerified);
    
    // Pending applications
    List<Company> findByCompanyTypeAndIsVerifiedFalse(CompanyType companyType);
}