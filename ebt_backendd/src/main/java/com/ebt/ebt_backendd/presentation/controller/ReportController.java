package com.ebt.ebt_backendd.presentation.controller;

import com.ebt.ebt_backendd.domain.model.AllocationSummary;
import com.ebt.ebt_backendd.infrastructure.repository.AllocationSummaryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final AllocationSummaryRepository summaryRepository;

    public record G1SummaryDTO(Long companyId,
                               String companyName,
                               Integer totalRequests,
                               Integer approvedRequests,
                               Integer rejectedRequests,
                               Integer errorRequests,
                               java.math.BigDecimal totalAllocatedCapacity,
                               java.math.BigDecimal totalRejectedCapacity,
                               java.math.BigDecimal totalAmount,
                               java.math.BigDecimal totalDiscountAmount,
                               java.math.BigDecimal finalAmount) {}

    public record AllocationSummaryDTO(Long id,
                                      LocalDate summaryDate,
                                      Long companyId,
                                      String companyName,
                                      Integer totalRequests,
                                      Integer approvedRequests,
                                      Integer rejectedRequests,
                                      Integer errorRequests,
                                      java.math.BigDecimal totalAllocatedCapacity,
                                      java.math.BigDecimal totalRejectedCapacity,
                                      java.math.BigDecimal totalAmount,
                                      java.math.BigDecimal totalDiscountAmount,
                                      java.math.BigDecimal finalAmount,
                                      Boolean isProcessed,
                                      String processingNotes,
                                      String createdAt,
                                      String updatedAt) {}

    private List<G1SummaryDTO> mapToG1Dto(List<AllocationSummary> summaries) {
        return summaries.stream().map(s -> new G1SummaryDTO(
                s.getCompany() != null ? s.getCompany().getId() : null,
                s.getCompany() != null ? s.getCompany().getName() : null,
                s.getTotalRequests(),
                s.getApprovedRequests(),
                s.getRejectedRequests(),
                s.getErrorRequests(),
                s.getTotalAllocatedCapacity(),
                s.getTotalRejectedCapacity(),
                s.getTotalAmount(),
                s.getTotalDiscountAmount(),
                s.getFinalAmount()
        )).collect(Collectors.toList());
    }

    private List<AllocationSummaryDTO> mapToAllocationSummaryDto(List<AllocationSummary> summaries) {
        return summaries.stream().map(s -> new AllocationSummaryDTO(
                s.getId(),
                s.getSummaryDate(),
                s.getCompany() != null ? s.getCompany().getId() : null,
                s.getCompany() != null ? s.getCompany().getName() : null,
                s.getTotalRequests(),
                s.getApprovedRequests(),
                s.getRejectedRequests(),
                s.getErrorRequests(),
                s.getTotalAllocatedCapacity(),
                s.getTotalRejectedCapacity(),
                s.getTotalAmount(),
                s.getTotalDiscountAmount(),
                s.getFinalAmount(),
                s.getIsProcessed(),
                s.getProcessingNotes(),
                s.getCreatedAt() != null ? s.getCreatedAt().toString() : null,
                s.getUpdatedAt() != null ? s.getUpdatedAt().toString() : null
        )).collect(Collectors.toList());
    }

    @GetMapping("/g1-summary")
    @PreAuthorize("hasAnyRole('CARRIER','SHIPPER')")
    public ResponseEntity<List<G1SummaryDTO>> getG1Summary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long companyId) {

        // Seçilen tarihi kullan, yoksa bugün
        LocalDate selectedDate = (date != null) ? date : LocalDate.now();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object principal = auth != null ? auth.getPrincipal() : null;

        boolean isCarrier = principal instanceof com.ebt.ebt_backendd.domain.model.User u && u.hasRole("CARRIER");
        if (!isCarrier) {
            // SHIPPER: force to own company
            if (!(principal instanceof com.ebt.ebt_backendd.domain.model.User su) || su.getCompany() == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            // SHIPPER sadece kendi şirketinin tahsisatlarını görebilir
            companyId = su.getCompany().getId();
        }

        List<AllocationSummary> summaries = (companyId != null)
                ? summaryRepository.findBySummaryDateAndCompanyId(selectedDate, companyId)
                : summaryRepository.findBySummaryDate(selectedDate);

        return ResponseEntity.ok(mapToG1Dto(summaries));
    }

    @GetMapping("/allocation-summaries")
    @PreAuthorize("hasAnyRole('CARRIER','SHIPPER')")
    public ResponseEntity<List<AllocationSummaryDTO>> getAllocationSummaries(
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object principal = auth != null ? auth.getPrincipal() : null;

        boolean isCarrier = principal instanceof com.ebt.ebt_backendd.domain.model.User u && u.hasRole("CARRIER");
        if (!isCarrier) {
            // SHIPPER: force to own company
            if (!(principal instanceof com.ebt.ebt_backendd.domain.model.User su) || su.getCompany() == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            // SHIPPER sadece kendi şirketinin tahsisatlarını görebilir
            companyId = su.getCompany().getId();
        }

        List<AllocationSummary> summaries;
        
        if (startDate != null && endDate != null) {
            if (companyId != null) {
                summaries = summaryRepository.findByCompanyIdAndSummaryDateBetween(companyId, startDate, endDate);
            } else {
                summaries = summaryRepository.findBySummaryDateBetween(startDate, endDate);
            }
        } else if (companyId != null) {
            summaries = summaryRepository.findByCompanyId(companyId);
        } else {
            summaries = summaryRepository.findAll();
        }

        return ResponseEntity.ok(mapToAllocationSummaryDto(summaries));
    }
}

