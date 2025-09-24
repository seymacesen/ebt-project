package com.ebt.ebt_backendd.application.service;

import com.ebt.ebt_backendd.domain.model.Company;
import com.ebt.ebt_backendd.domain.model.CompanyType;
import com.ebt.ebt_backendd.domain.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    public Optional<Company> findById(Long id) {
        return companyRepository.findById(id);
    }

    public Company saveCompany(Company company) {
        log.info("Saving company: {}", company.getName());
        return companyRepository.save(company);
    }

    public Optional<Company> findByEmail(String email) {
        return companyRepository.findByEmail(email);
    }

    public List<Company> findAllCompanies() {
        return companyRepository.findAll();
    }

    public boolean existsByEmail(String email) {
        return companyRepository.existsByEmail(email);
    }

    public void deleteById(Long id) {
        log.info("Deleting company with ID: {}", id);
        companyRepository.deleteById(id);
    }

    // Company verification methods
    public Company verifyCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        
        company.setIsVerified(true);
        log.info("Company verified: {}", company.getName());
        
        return companyRepository.save(company);
    }

    public Company unverifyCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        
        company.setIsVerified(false);
        log.info("Company unverified: {}", company.getName());
        
        return companyRepository.save(company);
    }

    // Company activation methods
    public Company activateCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        
        company.setIsActive(true);
        log.info("Company activated: {}", company.getName());
        
        return companyRepository.save(company);
    }

    public Company deactivateCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        
        company.setIsActive(false);
        log.info("Company deactivated: {}", company.getName());
        
        return companyRepository.save(company);
    }

    public List<Company> findActiveCompanies() {
        return companyRepository.findByIsActive(true);
    }

    public List<Company> findVerifiedCompanies() {
        return companyRepository.findByIsVerified(true);
    }

    public List<Company> findByCompanyType(CompanyType companyType) {
        return companyRepository.findByCompanyType(companyType);
    }

    public List<Company> findByCompanyTypeAndActive(CompanyType companyType, Boolean isActive) {
        return companyRepository.findByCompanyTypeAndIsActive(companyType, isActive);
    }

    public List<Company> findActiveCompaniesOrdered() {
        return companyRepository.findByIsActiveOrderByCreatedAtAsc(true);
    }

    /**
     * Get company by ID
     */
    public Company getCompanyById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with ID: " + id));
    }
}
