package com.ebt.ebt_backendd.presentation.controller;

import com.ebt.ebt_backendd.application.service.LocationService;
import com.ebt.ebt_backendd.domain.model.Location;
import com.ebt.ebt_backendd.domain.model.LocationStatus;
import com.ebt.ebt_backendd.presentation.dto.LocationRequestDTO;
import com.ebt.ebt_backendd.presentation.dto.LocationResponseDTO;
import com.ebt.ebt_backendd.presentation.mapper.LocationMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;
    private final LocationMapper locationMapper;
    private final com.ebt.ebt_backendd.application.service.UserApplicationService userService;

    // SHIPPER: Yeni nokta oluşturma
    @PostMapping("/company/{companyId}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('CARRIER') or (hasRole('SHIPPER') and #companyId == principal.company?.id)")
    public ResponseEntity<?> createLocation(
            @PathVariable Long companyId,
            @Valid @RequestBody LocationRequestDTO requestDTO) {
        try {
            Location location = locationMapper.toEntity(requestDTO);
            Location savedLocation = locationService.createLocation(location, companyId);
            LocationResponseDTO responseDTO = locationMapper.toResponseDTO(savedLocation);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
        } catch (com.ebt.ebt_backendd.domain.exception.DuplicateResourceException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(java.util.Map.of("message", ex.getMessage()));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", ex.getMessage()));
        }
    }

    // CARRIER/SHIPPER: Oturum açan kullanıcının şirketine nokta oluşturma
    @PostMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CARRIER','SHIPPER')")
    public ResponseEntity<?> createLocationForCurrentCompany(
            @Valid @RequestBody LocationRequestDTO requestDTO) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        String username = authentication.getName();
        var userOpt = userService.getUserByUsername(username);
        if (userOpt.isEmpty() || userOpt.get().getCompany() == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            Long companyId = userOpt.get().getCompany().getId();
            Location location = locationMapper.toEntity(requestDTO);
            Location savedLocation = locationService.createLocation(location, companyId);
            LocationResponseDTO responseDTO = locationMapper.toResponseDTO(savedLocation);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
        } catch (com.ebt.ebt_backendd.domain.exception.DuplicateResourceException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(java.util.Map.of("message", ex.getMessage()));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", ex.getMessage()));
        }
    }

    // Nokta detayını getirme
    @GetMapping("/{id}")
    public ResponseEntity<LocationResponseDTO> getLocationById(@PathVariable Long id) {
        Optional<Location> location = locationService.findById(id);
        return location.map(l -> ResponseEntity.ok(locationMapper.toResponseDTO(l)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Tüm noktaları listeleme
    @GetMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CARRIER','SHIPPER')")
    public ResponseEntity<List<LocationResponseDTO>> getAllLocations() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication != null ? authentication.getPrincipal() : null;

        List<Location> locations;
        if (principal instanceof com.ebt.ebt_backendd.domain.model.User user && user.hasRole("CARRIER")) {
            locations = locationService.findAllLocations();
        } else if (principal instanceof com.ebt.ebt_backendd.domain.model.User userShipper && userShipper.getCompany() != null) {
            locations = locationService.findByCompanyId(userShipper.getCompany().getId());
        } else {
            locations = java.util.Collections.emptyList();
        }

        List<LocationResponseDTO> responseDTOs = locations.stream()
                .map(locationMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // CARRIER: Nokta onaylama
    @PutMapping("/{id}/approve")
    public ResponseEntity<LocationResponseDTO> approveLocation(
            @PathVariable Long id,
            @RequestParam String approvedBy) {
        
        Location approvedLocation = locationService.approveLocation(id, approvedBy);
        LocationResponseDTO responseDTO = locationMapper.toResponseDTO(approvedLocation);
        return ResponseEntity.ok(responseDTO);
    }

    // CARRIER: Nokta reddetme
    @PutMapping("/{id}/reject")
    public ResponseEntity<LocationResponseDTO> rejectLocation(
            @PathVariable Long id,
            @RequestParam String rejectedBy) {
        
        Location rejectedLocation = locationService.rejectLocation(id, rejectedBy);
        LocationResponseDTO responseDTO = locationMapper.toResponseDTO(rejectedLocation);
        return ResponseEntity.ok(responseDTO);
    }

    // Duruma göre noktaları listeleme
    @GetMapping("/status/{status}")
    public ResponseEntity<List<LocationResponseDTO>> getLocationsByStatus(@PathVariable LocationStatus status) {
        List<Location> locations = locationService.findByStatus(status);
        List<LocationResponseDTO> responseDTOs = locations.stream()
                .map(locationMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // Şirkete göre noktaları listeleme
    @GetMapping("/company/{companyId}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('CARRIER') or (hasRole('SHIPPER') and #companyId == principal.company?.id)")
    public ResponseEntity<List<LocationResponseDTO>> getLocationsByCompany(@PathVariable Long companyId) {
        List<Location> locations = locationService.findByCompanyId(companyId);
        List<LocationResponseDTO> responseDTOs = locations.stream()
                .map(locationMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // CARRIER: Onay bekleyen noktaları listeleme
    @GetMapping("/pending")
    public ResponseEntity<List<LocationResponseDTO>> getPendingLocations() {
        List<Location> locations = locationService.findPendingLocations();
        List<LocationResponseDTO> responseDTOs = locations.stream()
                .map(locationMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // Onaylanmış noktaları listeleme
    @GetMapping("/approved")
    public ResponseEntity<List<LocationResponseDTO>> getApprovedLocations() {
        List<Location> locations = locationService.findApprovedLocations();
        List<LocationResponseDTO> responseDTOs = locations.stream()
                .map(locationMapper::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    // Nokta silme
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLocation(@PathVariable Long id) {
        locationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

