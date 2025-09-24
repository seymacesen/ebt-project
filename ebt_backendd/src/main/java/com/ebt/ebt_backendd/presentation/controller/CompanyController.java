package com.ebt.ebt_backendd.presentation.controller;

import com.ebt.ebt_backendd.application.service.CompanyService;
import com.ebt.ebt_backendd.domain.model.Company;
import com.ebt.ebt_backendd.domain.model.CompanyType;
import com.ebt.ebt_backendd.presentation.dto.CompanyRequestDTO;
import com.ebt.ebt_backendd.presentation.dto.CompanyResponseDTO;
import com.ebt.ebt_backendd.presentation.mapper.CompanyMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;
    private final CompanyMapper companyMapper;

    @PostMapping
    public ResponseEntity<CompanyResponseDTO> createCompany(@Valid @RequestBody CompanyRequestDTO requestDTO) {
        log.info("Creating new company: {}", requestDTO.getName());
        Company company = companyMapper.toEntity(requestDTO);
        Company savedCompany = companyService.saveCompany(company);
        CompanyResponseDTO responseDTO = companyMapper.toResponseDTO(savedCompany);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompanyResponseDTO> getCompanyById(@PathVariable Long id) {
        log.info("Getting company by ID: {}", id);
        Optional<Company> company = companyService.findById(id);
        return company.map(c -> ResponseEntity.ok(companyMapper.toResponseDTO(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<CompanyResponseDTO>> getAllCompanies() {
        log.info("Getting all companies");
        List<Company> companies = companyService.findAllCompanies();
        List<CompanyResponseDTO> responseDTOs = companies.stream()
                .map(companyMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCompany(@PathVariable Long id) {
        log.info("Deleting company with ID: {}", id);
        companyService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Company verification endpoints
    @PutMapping("/{id}/verify")
    public ResponseEntity<CompanyResponseDTO> verifyCompany(@PathVariable Long id) {
        log.info("Verifying company with ID: {}", id);
        Company verifiedCompany = companyService.verifyCompany(id);
        CompanyResponseDTO responseDTO = companyMapper.toResponseDTO(verifiedCompany);
        return ResponseEntity.ok(responseDTO);
    }

    @PutMapping("/{id}/unverify")
    public ResponseEntity<CompanyResponseDTO> unverifyCompany(@PathVariable Long id) {
        log.info("Unverifying company with ID: {}", id);
        Company unverifiedCompany = companyService.unverifyCompany(id);
        CompanyResponseDTO responseDTO = companyMapper.toResponseDTO(unverifiedCompany);
        return ResponseEntity.ok(responseDTO);
    }

    // Company activation endpoints
    @PutMapping("/{id}/activate")
    public ResponseEntity<CompanyResponseDTO> activateCompany(@PathVariable Long id) {
        log.info("Activating company with ID: {}", id);
        Company activatedCompany = companyService.activateCompany(id);
        CompanyResponseDTO responseDTO = companyMapper.toResponseDTO(activatedCompany);
        return ResponseEntity.ok(responseDTO);
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<CompanyResponseDTO> deactivateCompany(@PathVariable Long id) {
        log.info("Deactivating company with ID: {}", id);
        Company deactivatedCompany = companyService.deactivateCompany(id);
        CompanyResponseDTO responseDTO = companyMapper.toResponseDTO(deactivatedCompany);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/type/{companyType}")
    public ResponseEntity<List<CompanyResponseDTO>> getCompaniesByType(@PathVariable CompanyType companyType) {
        log.info("Getting companies by type: {}", companyType);
        List<Company> companies = companyService.findByCompanyType(companyType);
        List<CompanyResponseDTO> responseDTOs = companies.stream()
                .map(companyMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/active")
    public ResponseEntity<List<CompanyResponseDTO>> getActiveCompanies() {
        log.info("Getting active companies");
        List<Company> companies = companyService.findActiveCompanies();
        List<CompanyResponseDTO> responseDTOs = companies.stream()
                .map(companyMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/verified")
    public ResponseEntity<List<CompanyResponseDTO>> getVerifiedCompanies() {
        log.info("Getting verified companies");
        List<Company> companies = companyService.findVerifiedCompanies();
        List<CompanyResponseDTO> responseDTOs = companies.stream()
                .map(companyMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/pending-verification")
    public ResponseEntity<List<CompanyResponseDTO>> getPendingVerificationCompanies() {
        log.info("Getting companies pending verification");
        List<Company> companies = companyService.findActiveCompanies().stream()
                .filter(company -> !company.getIsVerified())
                .collect(Collectors.toList());
        List<CompanyResponseDTO> responseDTOs = companies.stream()
                .map(companyMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }
}
