package com.ebt.ebt_backendd.infrastructure.service;


import com.ebt.ebt_backendd.domain.model.*;
import com.ebt.ebt_backendd.infrastructure.repository.AllocationSummaryRepository;
import com.ebt.ebt_backendd.domain.repository.CapacityRequestRepository;

import com.ebt.ebt_backendd.infrastructure.util.TimeWindowValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AllocationBatchService {


    private final CapacityRequestRepository capacityRequestRepository;

    private final AllocationSummaryRepository summaryRepository;
    private final TimeWindowValidator timeWindowValidator;

    /**
     * Daily batch job to process allocations and generate summaries.
     * Runs at 13:00 Turkish time every day.
     */
    @Scheduled(cron = "0 0 13 * * *", zone = "Europe/Istanbul")
    @Transactional
    public void processDailyAllocations() {
        log.info("Starting daily allocation batch processing");
        
        try {
            // Get today's date for current day processing
            LocalDate today = timeWindowValidator.getCurrentDateTime().toLocalDate();
            
            // Get all requests for today
            List<CapacityRequest> requests = capacityRequestRepository.findByRequestDate(today);
            
            if (requests.isEmpty()) {
                log.info("No requests found for date: {}", today);
                return;
            }

            // Group requests by company
            Map<Company, List<CapacityRequest>> requestsByCompany = requests.stream()
                    .collect(Collectors.groupingBy(request -> request.getLocation().getCompany()));

            // Process each company's requests
            for (Map.Entry<Company, List<CapacityRequest>> entry : requestsByCompany.entrySet()) {
                try {
                    processCompanyRequests(entry.getKey(), entry.getValue(), today);
                } catch (Exception e) {
                    log.error("Error processing requests for company {}: {}", 
                            entry.getKey().getId(), e.getMessage(), e);
                }
            }

            log.info("Completed daily allocation batch processing for date: {}", today);
            
        } catch (Exception e) {
            log.error("Error during daily allocation batch processing: {}", e.getMessage(), e);
            throw e;
        }
    }

    private void processCompanyRequests(Company company, List<CapacityRequest> requests, LocalDate summaryDate) {
        log.debug("Processing {} requests for company {}", requests.size(), company.getId());

        // Calculate summary statistics
        int totalRequests = requests.size();
        int approvedRequests = 0;
        int rejectedRequests = 0;
        int errorRequests = 0;
        BigDecimal totalAllocatedCapacity = BigDecimal.ZERO;
        BigDecimal totalRejectedCapacity = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalDiscountAmount = BigDecimal.ZERO;
        BigDecimal finalAmount = BigDecimal.ZERO;

        // Process each request
        for (CapacityRequest request : requests) {
            switch (request.getStatus()) {
                case PENDING:
                    // Pending requests should not exist at this point
                    log.warn("Found pending request {} during batch processing", request.getId());
                    break;
                case APPROVED:
                    approvedRequests++;
                    totalAllocatedCapacity = totalAllocatedCapacity.add(BigDecimal.valueOf(request.getRequestedCapacity()));
                    totalAmount = totalAmount.add(request.getTotalPrice() != null ? request.getTotalPrice() : BigDecimal.ZERO);
                    totalDiscountAmount = totalDiscountAmount.add(request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO);
                    finalAmount = finalAmount.add(request.getFinalPrice() != null ? request.getFinalPrice() : BigDecimal.ZERO);
                    break;
                case REJECTED:
                    rejectedRequests++;
                    totalRejectedCapacity = totalRejectedCapacity.add(BigDecimal.valueOf(request.getRequestedCapacity()));
                    break;
                case ERROR:
                    errorRequests++;
                    break;
            }
        }

        // Create or update summary
        List<AllocationSummary> existingSummaries = summaryRepository
                .findBySummaryDateAndCompanyId(summaryDate, company.getId());
        AllocationSummary summary = existingSummaries.isEmpty() ? 
                AllocationSummary.builder()
                        .summaryDate(summaryDate)
                        .company(company)
                        .build() : 
                existingSummaries.get(0);

        // Update summary
        summary.setTotalRequests(totalRequests);
        summary.setApprovedRequests(approvedRequests);
        summary.setRejectedRequests(rejectedRequests);
        summary.setErrorRequests(errorRequests);
        summary.setTotalAllocatedCapacity(totalAllocatedCapacity);
        summary.setTotalRejectedCapacity(totalRejectedCapacity);
        summary.setTotalAmount(totalAmount);
        summary.setTotalDiscountAmount(totalDiscountAmount);
        summary.setFinalAmount(finalAmount);
        summary.setIsProcessed(true);
        summary.setProcessingNotes("Batch processed successfully");

        // Save summary
        summaryRepository.save(summary);
        
        log.info("Completed processing for company {}. Approved: {}, Rejected: {}, Errors: {}", 
                company.getId(), approvedRequests, rejectedRequests, errorRequests);
    }
}
