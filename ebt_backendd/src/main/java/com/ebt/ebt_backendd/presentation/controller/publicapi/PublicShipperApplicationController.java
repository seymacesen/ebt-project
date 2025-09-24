package com.ebt.ebt_backendd.presentation.controller.publicapi;

import com.ebt.ebt_backendd.application.service.PublicShipperApplicationService;
import com.ebt.ebt_backendd.presentation.dto.publicapi.PublicShipperApplicationRequestDTO;
import com.ebt.ebt_backendd.presentation.dto.publicapi.PublicShipperApplicationResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/public/shipper-applications")
@RequiredArgsConstructor
public class PublicShipperApplicationController {

	private final PublicShipperApplicationService applicationService;

	@PostMapping
	public ResponseEntity<PublicShipperApplicationResponseDTO> createApplication(
			@Valid @RequestBody PublicShipperApplicationRequestDTO request
	) {
		var created = applicationService.createShipperApplication(request);
		var response = PublicShipperApplicationResponseDTO.builder()
				.companyId(created.company().getId())
				.companyName(created.company().getName())
				.companyEmail(created.company().getEmail())
				.userId(created.user().getId())
				.username(created.user().getUsername())
				.userEmail(created.user().getEmail())
				.status("APPLICATION_RECEIVED")
				.build();
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping
	public ResponseEntity<List<PublicShipperApplicationResponseDTO>> getAllApplications() {
		var applications = applicationService.getAllShipperApplications();
		return ResponseEntity.ok(applications);
	}

	@PutMapping("/{id}/approve")
	public ResponseEntity<PublicShipperApplicationResponseDTO> approveApplication(@PathVariable Long id) {
		var approved = applicationService.approveShipperApplication(id);
		var response = PublicShipperApplicationResponseDTO.builder()
				.companyId(approved.company().getId())
				.companyName(approved.company().getName())
				.companyEmail(approved.company().getEmail())
				.userId(approved.user().getId())
				.username(approved.user().getUsername())
				.userEmail(approved.user().getEmail())
				.status("APPROVED")
				.build();
		return ResponseEntity.ok(response);
	}

	@PutMapping("/{id}/reject")
	public ResponseEntity<PublicShipperApplicationResponseDTO> rejectApplication(@PathVariable Long id) {
		var rejected = applicationService.rejectShipperApplication(id);
		var response = PublicShipperApplicationResponseDTO.builder()
				.companyId(rejected.company().getId())
				.companyName(rejected.company().getName())
				.companyEmail(rejected.company().getEmail())
				.userId(rejected.user().getId())
				.username(rejected.user().getUsername())
				.userEmail(rejected.user().getEmail())
				.status("REJECTED")
				.build();
		return ResponseEntity.ok(response);
	}

	// Firma kendi başvurusunun durumunu kontrol edebilsin
	@GetMapping("/check-status/{companyEmail}")
	public ResponseEntity<PublicShipperApplicationResponseDTO> checkApplicationStatus(@PathVariable String companyEmail) {
		var application = applicationService.getShipperApplicationByEmail(companyEmail);
		if (application == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(application);
	}
}


