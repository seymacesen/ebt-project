package com.ebt.ebt_backendd.presentation.controller;

import com.ebt.ebt_backendd.application.service.CapacityRequestService;
import com.ebt.ebt_backendd.domain.model.CapacityRequest;
import com.ebt.ebt_backendd.domain.model.CapacityRequestStatus;
import com.ebt.ebt_backendd.presentation.dto.CapacityRequestRequestDTO;
import com.ebt.ebt_backendd.presentation.dto.CapacityRequestResponseDTO;
import com.ebt.ebt_backendd.presentation.mapper.CapacityRequestMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/capacity-requests")
@RequiredArgsConstructor
public class CapacityRequestController {

    private final CapacityRequestService capacityRequestService;
    private final CapacityRequestMapper capacityRequestMapper;

    // SHIPPER: Yeni kapasite başvurusu oluşturma
    @PostMapping("/location/{locationId}/company/{companyId}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('CARRIER') or (hasRole('SHIPPER') and #companyId == principal.company.id)")
    public ResponseEntity<?> createCapacityRequest(
            @PathVariable Long locationId,
            @PathVariable Long companyId,
            @Valid @RequestBody CapacityRequestRequestDTO requestDTO) {
        try {
            CapacityRequest capacityRequest = capacityRequestMapper.toEntity(requestDTO);
            CapacityRequest savedRequest = capacityRequestService.createCapacityRequest(capacityRequest, locationId, companyId);
            CapacityRequestResponseDTO responseDTO = capacityRequestMapper.toResponseDTO(savedRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
        } catch (com.ebt.ebt_backendd.domain.exception.DuplicateResourceException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(java.util.Map.of("message", ex.getMessage()));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", ex.getMessage()));
        }
    }

    // Kapasite başvurusu detayını getirme
    @GetMapping("/{id}")
    public ResponseEntity<CapacityRequestResponseDTO> getCapacityRequestById(@PathVariable Long id) {
        Optional<CapacityRequest> request = capacityRequestService.findById(id);
        return request.map(r -> ResponseEntity.ok(capacityRequestMapper.toResponseDTO(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Tüm kapasite başvurularını listeleme
    @GetMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('CARRIER')")
    public ResponseEntity<List<CapacityRequestResponseDTO>> getAllCapacityRequests() {
        List<CapacityRequest> requests = capacityRequestService.findAllCapacityRequests();
        List<CapacityRequestResponseDTO> responseDTOs = requests.stream()
                .map(capacityRequestMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // CARRIER: Kapasite başvurusu onaylama
    @PutMapping("/{id}/approve")
    public ResponseEntity<CapacityRequestResponseDTO> approveCapacityRequest(
            @PathVariable Long id,
            @RequestParam String approvedBy) {

        CapacityRequest approvedRequest = capacityRequestService.approveCapacityRequest(id, approvedBy);
        CapacityRequestResponseDTO responseDTO = capacityRequestMapper.toResponseDTO(approvedRequest);
        return ResponseEntity.ok(responseDTO);
    }

    // CARRIER: Kapasite başvurusu reddetme
    @PutMapping("/{id}/reject")
    public ResponseEntity<CapacityRequestResponseDTO> rejectCapacityRequest(
            @PathVariable Long id,
            @RequestParam String rejectedBy) {

        CapacityRequest rejectedRequest = capacityRequestService.rejectCapacityRequest(id, rejectedBy);
        CapacityRequestResponseDTO responseDTO = capacityRequestMapper.toResponseDTO(rejectedRequest);
        return ResponseEntity.ok(responseDTO);
    }

    // Duruma göre kapasite başvurularını listeleme
    @GetMapping("/status/{status}")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CARRIER','SHIPPER')")
    public ResponseEntity<List<CapacityRequestResponseDTO>> getCapacityRequestsByStatus(@PathVariable CapacityRequestStatus status) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication != null ? authentication.getPrincipal() : null;

        List<CapacityRequest> requests;
        if (principal instanceof com.ebt.ebt_backendd.domain.model.User user && user.hasRole("CARRIER")) {
            requests = capacityRequestService.findByStatus(status);
        } else if (principal instanceof com.ebt.ebt_backendd.domain.model.User userShipper && userShipper.getCompany() != null) {
            requests = capacityRequestService.findByCompanyIdAndStatus(userShipper.getCompany().getId(), status);
        } else {
            requests = java.util.Collections.emptyList();
        }

        List<CapacityRequestResponseDTO> responseDTOs = requests.stream()
                .map(capacityRequestMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // Şirkete göre kapasite başvurularını listeleme (SHIPPER için kendi başvuruları)
    @GetMapping("/company/{companyId}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('CARRIER') or (hasRole('SHIPPER') and #companyId == principal.company?.id)")
    public ResponseEntity<List<CapacityRequestResponseDTO>> getCapacityRequestsByCompany(@PathVariable Long companyId) {
        List<CapacityRequest> requests = capacityRequestService.findByCompanyId(companyId);
        List<CapacityRequestResponseDTO> responseDTOs = requests.stream()
                .map(capacityRequestMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // Şirket ve duruma göre kapasite başvurularını listeleme
    @GetMapping("/company/{companyId}/status/{status}")
    public ResponseEntity<List<CapacityRequestResponseDTO>> getCapacityRequestsByCompanyAndStatus(
            @PathVariable Long companyId,
            @PathVariable CapacityRequestStatus status) {
        List<CapacityRequest> requests = capacityRequestService.findByCompanyIdAndStatus(companyId, status);
        List<CapacityRequestResponseDTO> responseDTOs = requests.stream()
                .map(capacityRequestMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // Noktaya göre kapasite başvurularını listeleme
    @GetMapping("/location/{locationId}")
    public ResponseEntity<List<CapacityRequestResponseDTO>> getCapacityRequestsByLocation(@PathVariable Long locationId) {
        List<CapacityRequest> requests = capacityRequestService.findByLocationId(locationId);
        List<CapacityRequestResponseDTO> responseDTOs = requests.stream()
                .map(capacityRequestMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // Tarihe göre kapasite başvurularını listeleme
    @GetMapping("/date/{requestDate}")
    public ResponseEntity<List<CapacityRequestResponseDTO>> getCapacityRequestsByDate(@PathVariable String requestDate) {
        // String'i LocalDate'e çevir (yyyy-MM-dd formatında)
        java.time.LocalDate date = java.time.LocalDate.parse(requestDate);
        List<CapacityRequest> requests = capacityRequestService.findByRequestDate(date);
        List<CapacityRequestResponseDTO> responseDTOs = requests.stream()
                .map(capacityRequestMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // CARRIER: Onay bekleyen kapasite başvurularını listeleme
    @GetMapping("/pending")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CARRIER','SHIPPER')")
    public ResponseEntity<List<CapacityRequestResponseDTO>> getPendingCapacityRequests() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication != null ? authentication.getPrincipal() : null;

        List<CapacityRequest> requests;
        if (principal instanceof com.ebt.ebt_backendd.domain.model.User user && user.hasRole("CARRIER")) {
            requests = capacityRequestService.findPendingRequests();
        } else if (principal instanceof com.ebt.ebt_backendd.domain.model.User userShipper && userShipper.getCompany() != null) {
            requests = capacityRequestService.findByCompanyIdAndStatus(userShipper.getCompany().getId(), CapacityRequestStatus.PENDING);
        } else {
            requests = java.util.Collections.emptyList();
        }

        List<CapacityRequestResponseDTO> responseDTOs = requests.stream()
                .map(capacityRequestMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // Onaylanmış kapasite başvurularını listeleme
    @GetMapping("/approved")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CARRIER','SHIPPER')")
    public ResponseEntity<List<CapacityRequestResponseDTO>> getApprovedCapacityRequests() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication != null ? authentication.getPrincipal() : null;

        List<CapacityRequest> requests;
        if (principal instanceof com.ebt.ebt_backendd.domain.model.User user && user.hasRole("CARRIER")) {
            requests = capacityRequestService.findApprovedRequests();
        } else if (principal instanceof com.ebt.ebt_backendd.domain.model.User userShipper && userShipper.getCompany() != null) {
            requests = capacityRequestService.findByCompanyIdAndStatus(userShipper.getCompany().getId(), CapacityRequestStatus.APPROVED);
        } else {
            requests = java.util.Collections.emptyList();
        }

        List<CapacityRequestResponseDTO> responseDTOs = requests.stream()
                .map(capacityRequestMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // Kapasite başvurusu silme
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCapacityRequest(@PathVariable Long id) {
        capacityRequestService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
