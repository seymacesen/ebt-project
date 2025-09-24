package com.ebt.ebt_backendd.application.service;

import com.ebt.ebt_backendd.domain.model.Company;
import com.ebt.ebt_backendd.domain.model.Location;
import com.ebt.ebt_backendd.domain.model.LocationStatus;
import com.ebt.ebt_backendd.domain.repository.LocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final LocationRepository locationRepository;
    private final CompanyService companyService;

    // Nokta oluşturma (SHIPPER tarafından)
    public Location createLocation(Location location, Long companyId) {
        // Şirketi kontrol et
        Company company = companyService.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        
        // Şirketin onaylanmış olup olmadığını kontrol et
        if (!company.getIsVerified() || !company.getIsActive()) {
            throw new RuntimeException("Company must be verified and active to create locations");
        }
        
        // Şirketin SHIPPER türünde olduğunu kontrol et
        if (company.getCompanyType() != com.ebt.ebt_backendd.domain.model.CompanyType.SHIPPER) {
            throw new RuntimeException("Only SHIPPER companies can create locations");
        }
        
        // Nokta adının benzersiz olduğunu kontrol et
        if (locationRepository.existsByName(location.getName())) {
            throw new com.ebt.ebt_backendd.domain.exception.DuplicateResourceException("Location name already exists");
        }
        
        location.setCompany(company);
        location.setStatus(LocationStatus.PENDING);
        
        return locationRepository.save(location);
    }

    // Nokta onaylama (CARRIER tarafından)
    public Location approveLocation(Long locationId, String approvedBy) {
        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Location not found"));
        
        location.setStatus(LocationStatus.APPROVED);
        location.setApprovedBy(approvedBy);
        location.setApprovalDate(LocalDateTime.now());
        
        return locationRepository.save(location);
    }

    // Nokta reddetme (CARRIER tarafından)
    public Location rejectLocation(Long locationId, String rejectedBy) {
        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Location not found"));
        
        location.setStatus(LocationStatus.REJECTED);
        location.setApprovedBy(rejectedBy);
        
        return locationRepository.save(location);
    }

    // Nokta bulma
    public Optional<Location> findById(Long id) {
        return locationRepository.findById(id);
    }

    // Tüm noktaları listeleme
    public List<Location> findAllLocations() {
        return locationRepository.findAll();
    }

    // Duruma göre noktaları listeleme
    public List<Location> findByStatus(LocationStatus status) {
        return locationRepository.findByStatus(status);
    }

    // Şirkete göre noktaları listeleme
    public List<Location> findByCompanyId(Long companyId) {
        return locationRepository.findByCompanyId(companyId);
    }

    // Şirket ve duruma göre noktaları listeleme
    public List<Location> findByCompanyIdAndStatus(Long companyId, LocationStatus status) {
        return locationRepository.findByCompanyIdAndStatus(companyId, status);
    }

    // Onay bekleyen noktaları listeleme (CARRIER için)
    public List<Location> findPendingLocations() {
        return locationRepository.findByStatusOrderByCreatedAtAsc(LocationStatus.PENDING);
    }

    // Onaylanmış noktaları listeleme
    public List<Location> findApprovedLocations() {
        return locationRepository.findByStatus(LocationStatus.APPROVED);
    }

    // Nokta silme
    public void deleteById(Long id) {
        locationRepository.deleteById(id);
    }

    // Nokta adına göre bulma
    public Optional<Location> findByName(String name) {
        return locationRepository.findByName(name);
    }

    // Nokta adının var olup olmadığını kontrol etme
    public boolean existsByName(String name) {
        return locationRepository.existsByName(name);
    }
}
