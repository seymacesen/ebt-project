package com.ebt.ebt_backendd.application.service;

import com.ebt.ebt_backendd.domain.exception.TimeWindowException;
import com.ebt.ebt_backendd.domain.model.*;
import com.ebt.ebt_backendd.domain.repository.CapacityRequestRepository;
import com.ebt.ebt_backendd.infrastructure.util.TimeWindowValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CapacityRequestService {

    private final CapacityRequestRepository capacityRequestRepository;
    private final LocationService locationService;
    private final TimeWindowValidator timeWindowValidator;
    private final AllocationService allocationService;
    private final InvoiceService invoiceService;

    // SHIPPER: Kapasite başvurusu oluşturma
    public CapacityRequest createCapacityRequest(CapacityRequest capacityRequest, Long locationId, Long companyId) {
        // Zaman penceresi kontrolü
        if (!timeWindowValidator.isWithinCapacityRequestWindow()) {
            throw new TimeWindowException("Capacity requests can only be made between 08:00-17:30 Turkish time");
        }

        // Noktayı kontrol et
        Location location = locationService.findById(locationId)
                .orElseThrow(() -> new RuntimeException("Location not found"));

        // Noktanın bu şirkete ait olduğunu kontrol et
        if (!location.getCompany().getId().equals(companyId)) {
            throw new RuntimeException("Location does not belong to this company");
        }

        // Noktanın onaylanmış olduğunu kontrol et
        if (location.getStatus() != LocationStatus.APPROVED) {
            throw new RuntimeException("Location must be approved to create capacity requests");
        }

        // Şirketin onaylanmış SHIPPER olduğunu kontrol et
        Company company = location.getCompany();
        if (!company.getIsVerified() || !company.getIsActive()) {
            throw new RuntimeException("Company must be verified and active to create capacity requests");
        }
        if (company.getCompanyType() != CompanyType.SHIPPER) {
            throw new RuntimeException("Only SHIPPER companies can create capacity requests");
        }

        // Talep edilen kapasitenin nokta maksimum kapasitesini aşmadığını kontrol et
        if (capacityRequest.getRequestedCapacity() > location.getMaxCapacity()) {
            throw new RuntimeException("Requested capacity cannot exceed location max capacity");
        }

        // Bu nokta için yarın tarihli başvuru zaten var mı kontrol et
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        if (capacityRequestRepository.existsByLocationIdAndRequestDate(locationId, tomorrow)) {
            throw new com.ebt.ebt_backendd.domain.exception.DuplicateResourceException("Capacity request already exists for this location and date");
        }

        // Başvuruyu kaydet
        capacityRequest.setLocation(location);
        capacityRequest.setRequestDate(tomorrow);  // Otomatik G+1
        capacityRequest.setStatus(CapacityRequestStatus.PENDING);

        return capacityRequestRepository.save(capacityRequest);
    }

    // CARRIER: Kapasite başvurusu onaylama
    public CapacityRequest approveCapacityRequest(Long requestId, String approvedBy) {
        CapacityRequest request = capacityRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Capacity request not found"));

        // AllocationService ile otomatik fiyatlandırma ve onay
        AllocationService.AllocationResult result = allocationService.evaluateCapacityRequest(request);
        
        if (result.isApproved()) {
            request.setStatus(CapacityRequestStatus.APPROVED);
            request.setApprovedBy(approvedBy);
            request.setApprovalDate(LocalDateTime.now());
            
            // Fiyatlandırma bilgilerini güncelle
            if (result.getPricing() != null) {
                request.setUnitPrice(result.getPricing().getUnitPrice());
                request.setTotalPrice(result.getPricing().getTotalPrice());
                request.setDiscountPercentage(result.getPricing().getDiscountPercentage());
                request.setDiscountAmount(result.getPricing().getDiscountAmount());
                request.setFinalPrice(result.getPricing().getFinalPrice());
                request.setPricingNotes("Otomatik fiyatlandırma - " + result.getReason());
            }
            
            // Capacity request'i kaydet
            request = capacityRequestRepository.save(request);
            
            // Otomatik fatura oluştur
            try {
                invoiceService.generateInvoice(request);
                log.info("Invoice generated automatically for approved capacity request: {}", requestId);
            } catch (Exception e) {
                log.error("Failed to generate invoice for capacity request {}: {}", requestId, e.getMessage());
                // Fatura oluşturulamadı ama capacity request onaylandı
            }
        } else {
            request.setStatus(CapacityRequestStatus.REJECTED);
            request.setPricingNotes("Red nedeni: " + result.getReason());
        }

        return capacityRequestRepository.save(request);
    }

    // CARRIER: Kapasite başvurusu reddetme
    public CapacityRequest rejectCapacityRequest(Long requestId, String rejectedBy) {
        CapacityRequest request = capacityRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Capacity request not found"));

        request.setStatus(CapacityRequestStatus.REJECTED);
        request.setApprovedBy(rejectedBy);

        return capacityRequestRepository.save(request);
    }

    // Başvuru bulma
    public Optional<CapacityRequest> findById(Long id) {
        return capacityRequestRepository.findById(id);
    }

    // Tüm başvuruları listeleme
    public List<CapacityRequest> findAllCapacityRequests() {
        return capacityRequestRepository.findAll();
    }

    // Duruma göre başvuruları listeleme
    public List<CapacityRequest> findByStatus(CapacityRequestStatus status) {
        return capacityRequestRepository.findByStatus(status);
    }

    // Şirkete göre başvuruları listeleme
    public List<CapacityRequest> findByCompanyId(Long companyId) {
        return capacityRequestRepository.findByLocationCompanyId(companyId);
    }

    // Şirket ve duruma göre başvuruları listeleme
    public List<CapacityRequest> findByCompanyIdAndStatus(Long companyId, CapacityRequestStatus status) {
        return capacityRequestRepository.findByLocationCompanyIdAndStatus(companyId, status);
    }

    // Noktaya göre başvuruları listeleme
    public List<CapacityRequest> findByLocationId(Long locationId) {
        return capacityRequestRepository.findByLocationId(locationId);
    }

    // Tarihe göre başvuruları listeleme
    public List<CapacityRequest> findByRequestDate(LocalDate requestDate) {
        return capacityRequestRepository.findByRequestDate(requestDate);
    }

    // Onay bekleyen başvuruları listeleme (CARRIER için)
    public List<CapacityRequest> findPendingRequests() {
        return capacityRequestRepository.findByStatusOrderByCreatedAtAsc(CapacityRequestStatus.PENDING);
    }

    // Onaylanmış başvuruları listeleme
    public List<CapacityRequest> findApprovedRequests() {
        return capacityRequestRepository.findByStatus(CapacityRequestStatus.APPROVED);
    }

    // Başvuru silme
    public void deleteById(Long id) {
        capacityRequestRepository.deleteById(id);
    }

    // Belirli bir nokta ve tarih için başvuru var mı kontrol etme
    public boolean existsByLocationIdAndRequestDate(Long locationId, LocalDate requestDate) {
        return capacityRequestRepository.existsByLocationIdAndRequestDate(locationId, requestDate);
    }
}
