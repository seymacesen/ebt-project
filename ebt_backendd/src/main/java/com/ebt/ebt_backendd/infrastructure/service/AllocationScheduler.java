package com.ebt.ebt_backendd.infrastructure.service;

import com.ebt.ebt_backendd.application.service.AllocationService;

import com.ebt.ebt_backendd.application.service.AllocationService.AllocationResult;
import com.ebt.ebt_backendd.domain.model.CapacityRequest;
import com.ebt.ebt_backendd.domain.model.CapacityRequestStatus;
import com.ebt.ebt_backendd.domain.repository.CapacityRequestRepository;
import com.ebt.ebt_backendd.infrastructure.util.TimeWindowValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AllocationScheduler {

    private final AllocationService allocationService;
    private final CapacityRequestRepository capacityRequestRepository;
    private final TimeWindowValidator timeWindowValidator;

    /**
     * Scheduled job to process allocations for G+1 requests.
     * Runs every day at 10:00 AM Turkish time.
     */
    @Scheduled(cron = "0 0 10 * * *", zone = "Europe/Istanbul")
    @Transactional
    public void processAllocations() {
        log.info("Starting scheduled allocation processing");
        
        try {
            if (!timeWindowValidator.isWithinAllocationWindow()) {
                log.warn("Allocation processing skipped - outside of allowed time window");
                return;
            }

            // Get tomorrow's date for G+1 processing
            LocalDate tomorrow = timeWindowValidator.getCurrentDateTime().plusDays(1).toLocalDate();
            
            // Get all pending capacity requests for tomorrow
            List<CapacityRequest> pendingRequests = capacityRequestRepository
                .findByStatusAndRequestDate(CapacityRequestStatus.PENDING, tomorrow);

            log.info("Found {} pending capacity requests for date: {}", pendingRequests.size(), tomorrow);

            // Process each request
            for (CapacityRequest request : pendingRequests) {
                try {
                    processRequest(request);
                } catch (Exception e) {
                    log.error("Error processing request {}: {}", request.getId(), e.getMessage(), e);
                }
            }

            log.info("Completed allocation processing for date: {}", tomorrow);
            
        } catch (Exception e) {
            log.error("Error during allocation processing: {}", e.getMessage(), e);
            throw e;
        }
    }

    private void processRequest(CapacityRequest request) {
        log.debug("Processing request {} for location {}", request.getId(), request.getLocation().getName());
        
        try {
            AllocationResult result = allocationService.evaluateCapacityRequest(request);
            
            if (result.isApproved()) {
                request.setStatus(CapacityRequestStatus.APPROVED);
                request.setApprovalDate(timeWindowValidator.getCurrentDateTime());
                log.info("Request {} approved with pricing: {}", request.getId(), result.getPricing());
            } else {
                request.setStatus(CapacityRequestStatus.REJECTED);
                log.info("Request {} rejected. Reason: {}", request.getId(), result.getReason());
            }
            
            capacityRequestRepository.save(request);
            
        } catch (Exception e) {
            log.error("Failed to process request {}: {}", request.getId(), e.getMessage());
            request.setStatus(CapacityRequestStatus.ERROR);
                            request.setPricingNotes("Processing error: " + e.getMessage());
            capacityRequestRepository.save(request);
            throw e;
        }
    }
}
