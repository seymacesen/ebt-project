package com.ebt.ebt_backendd.application.service;

import com.ebt.ebt_backendd.domain.model.Company;
import com.ebt.ebt_backendd.domain.model.CompanyType;
import com.ebt.ebt_backendd.domain.model.Role;
import com.ebt.ebt_backendd.domain.model.User;
import com.ebt.ebt_backendd.domain.model.UserStatus;
import com.ebt.ebt_backendd.domain.repository.CompanyRepository;
import com.ebt.ebt_backendd.domain.repository.RoleRepository;
import com.ebt.ebt_backendd.domain.repository.UserRepository;
import com.ebt.ebt_backendd.presentation.dto.publicapi.PublicShipperApplicationRequestDTO;
import com.ebt.ebt_backendd.presentation.dto.publicapi.PublicShipperApplicationResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicShipperApplicationService {

	private final CompanyRepository companyRepository;
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;
	private final ActivityService activityService;

	@Transactional
	public CreatedEntities createShipperApplication(PublicShipperApplicationRequestDTO request) {
		log.info("Creating shipper company application for {}", request.getCompanyName());

		// Create company as SHIPPER, not verified yet
		Company company = Company.builder()
				.name(request.getCompanyName())
				.description(request.getCompanyDescription())
				.companyType(CompanyType.SHIPPER)
				.address(request.getCompanyAddress())
				.phone(request.getCompanyPhone())
				.email(request.getCompanyEmail())
				.isActive(false)
				.isVerified(false)
				.build();
		Company savedCompany = companyRepository.save(company);

		// Fetch SHIPPER role
		Role shipperRole = roleRepository.findByName("SHIPPER")
				.orElseThrow(() -> new IllegalStateException("SHIPPER role not found"));

		// Create initial admin user for this company with SHIPPER role, PENDING status
		PublicShipperApplicationRequestDTO.InitialUserDTO u = request.getAdminUser();
		User user = User.builder()
				.username(u.getUsername())
				.email(u.getEmail())
				.password(passwordEncoder.encode(u.getPassword()))
				.firstName(u.getFirstName())
				.lastName(u.getLastName())
				.company(savedCompany)
				.roles(new java.util.HashSet<>(Collections.singletonList(shipperRole)))
				.status(UserStatus.PENDING)
				.isEmailVerified(true)
				.build();
		User savedUser = userRepository.save(user);

		// Log activity
		activityService.logCompanyApplicationReceived(savedCompany, savedUser);

		return new CreatedEntities(savedCompany, savedUser);
	}

	public List<PublicShipperApplicationResponseDTO> getAllShipperApplications() {
		log.info("Fetching all shipper applications");
		
		List<Company> pendingCompanies = companyRepository.findByCompanyTypeAndIsVerifiedFalse(CompanyType.SHIPPER);
		
		return pendingCompanies.stream()
				.map(company -> {
					User adminUser = userRepository.findByCompanyAndRolesContaining(company, 
							roleRepository.findByName("SHIPPER").orElse(null)).orElse(null);
					
					return PublicShipperApplicationResponseDTO.builder()
							.companyId(company.getId())
							.companyName(company.getName())
							.companyEmail(company.getEmail())
							.userId(adminUser != null ? adminUser.getId() : null)
							.username(adminUser != null ? adminUser.getUsername() : null)
							.userEmail(adminUser != null ? adminUser.getEmail() : null)
							.status("PENDING")
							.build();
				})
				.collect(Collectors.toList());
	}

	@Transactional
	public CreatedEntities approveShipperApplication(Long companyId) {
		log.info("Approving shipper application for company ID: {}", companyId);
		
		Company company = companyRepository.findById(companyId)
				.orElseThrow(() -> new IllegalArgumentException("Company not found"));
		
		company.setIsVerified(true);
		company.setIsActive(true);
		Company savedCompany = companyRepository.save(company);
		
		User adminUser = userRepository.findByCompanyAndRolesContaining(company, 
				roleRepository.findByName("SHIPPER").orElse(null)).orElse(null);
		if (adminUser != null) {
			adminUser.setStatus(UserStatus.ACTIVE);
			userRepository.save(adminUser);
		}
		
		// Log activity
		activityService.logCompanyApplicationApproved(savedCompany, adminUser);
		
		return new CreatedEntities(savedCompany, adminUser);
	}

	@Transactional
	public CreatedEntities rejectShipperApplication(Long companyId) {
		log.info("Rejecting shipper application for company ID: {}", companyId);
		
		Company company = companyRepository.findById(companyId)
				.orElseThrow(() -> new IllegalArgumentException("Company not found"));
		
		company.setIsActive(false);
		Company savedCompany = companyRepository.save(company);
		
		User adminUser = userRepository.findByCompanyAndRolesContaining(company, 
				roleRepository.findByName("SHIPPER").orElse(null)).orElse(null);
		if (adminUser != null) {
			adminUser.setStatus(UserStatus.INACTIVE);
			userRepository.save(adminUser);
		}
		
		// Log activity
		activityService.logCompanyApplicationRejected(savedCompany, adminUser);
		
		return new CreatedEntities(savedCompany, adminUser);
	}

	public PublicShipperApplicationResponseDTO getShipperApplicationByEmail(String companyEmail) {
		log.info("Fetching shipper application for email: {}", companyEmail);
		
		Company company = companyRepository.findByEmail(companyEmail).orElse(null);
		if (company == null || company.getCompanyType() != CompanyType.SHIPPER) {
			return null;
		}
		
		User adminUser = userRepository.findByCompanyAndRolesContaining(company, 
				roleRepository.findByName("SHIPPER").orElse(null)).orElse(null);
		
		String status = company.getIsVerified() ? "APPROVED" : "PENDING";
		if (!company.getIsActive()) {
			status = "REJECTED";
		}
		
		return PublicShipperApplicationResponseDTO.builder()
				.companyId(company.getId())
				.companyName(company.getName())
				.companyEmail(company.getEmail())
				.userId(adminUser != null ? adminUser.getId() : null)
				.username(adminUser != null ? adminUser.getUsername() : null)
				.userEmail(adminUser != null ? adminUser.getEmail() : null)
				.status(status)
				.build();
	}

	public record CreatedEntities(Company company, User user) {}
}


