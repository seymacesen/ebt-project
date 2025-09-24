package com.ebt.ebt_backendd.interfaces.controller;

import com.ebt.ebt_backendd.application.service.AllocationService;
import com.ebt.ebt_backendd.domain.model.AllocationRule;
import com.ebt.ebt_backendd.domain.model.CapacityRequest;
import com.ebt.ebt_backendd.infrastructure.repository.AllocationRuleRepository;
import com.ebt.ebt_backendd.domain.repository.CapacityRequestRepository;
import com.ebt.ebt_backendd.infrastructure.service.AllocationBatchService;
import com.ebt.ebt_backendd.infrastructure.util.TimeWindowValidator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/allocation")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Allocation Management", description = "Capacity allocation and business rules management")
public class AllocationController {

    private final AllocationService allocationService;
    private final AllocationRuleRepository allocationRuleRepository;
    private final CapacityRequestRepository capacityRequestRepository;
    private final AllocationBatchService allocationBatchService;
    private final TimeWindowValidator timeWindowValidator;

    @PostMapping("/evaluate")
    @Operation(summary = "Evaluate capacity request", description = "Evaluate a capacity request against allocation rules")
    public ResponseEntity<AllocationService.AllocationResult> evaluateCapacityRequest(
            @RequestBody CapacityRequest request) {
        
        log.info("Evaluating capacity request for location: {}", request.getLocation().getName());
        
        try {
            AllocationService.AllocationResult result = allocationService.evaluateCapacityRequest(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error evaluating capacity request: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/evaluate/{requestId}")
    @Operation(summary = "Evaluate existing capacity request", description = "Evaluate an existing capacity request by ID")
    public ResponseEntity<AllocationService.AllocationResult> evaluateExistingCapacityRequest(
            @PathVariable Long requestId) {
        
        log.info("Evaluating existing capacity request: {}", requestId);
        
        try {
            CapacityRequest request = capacityRequestRepository.findById(requestId)
                    .orElseThrow(() -> new IllegalArgumentException("Capacity request not found: " + requestId));
            
            AllocationService.AllocationResult result = allocationService.evaluateCapacityRequest(request);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            log.error("Capacity request not found: {}", requestId);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error evaluating capacity request: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/rules")
    @Operation(summary = "Get all allocation rules", description = "Retrieve all active allocation rules")
    public ResponseEntity<List<AllocationRule>> getAllocationRules() {
        log.info("Retrieving all allocation rules");
        
        try {
            List<AllocationRule> rules = allocationRuleRepository.findByIsActiveTrueOrderByPriorityAsc();
            return ResponseEntity.ok(rules);
        } catch (Exception e) {
            log.error("Error retrieving allocation rules: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/rules/{ruleId}")
    @Operation(summary = "Get allocation rule by ID", description = "Retrieve a specific allocation rule")
    public ResponseEntity<AllocationRule> getAllocationRule(@PathVariable Long ruleId) {
        log.info("Retrieving allocation rule: {}", ruleId);
        
        try {
            AllocationRule rule = allocationRuleRepository.findById(ruleId)
                    .orElseThrow(() -> new IllegalArgumentException("Allocation rule not found: " + ruleId));
            return ResponseEntity.ok(rule);
        } catch (IllegalArgumentException e) {
            log.error("Allocation rule not found: {}", ruleId);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error retrieving allocation rule: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/rules")
    @Operation(summary = "Create allocation rule", description = "Create a new allocation rule")
    public ResponseEntity<AllocationRule> createAllocationRule(@RequestBody AllocationRule rule) {
        log.info("Creating new allocation rule: {}", rule.getRuleName());
        
        try {
            AllocationRule savedRule = allocationRuleRepository.save(rule);
            return ResponseEntity.ok(savedRule);
        } catch (Exception e) {
            log.error("Error creating allocation rule: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/rules/{ruleId}")
    @Operation(summary = "Update allocation rule", description = "Update an existing allocation rule")
    public ResponseEntity<AllocationRule> updateAllocationRule(
            @PathVariable Long ruleId, 
            @RequestBody AllocationRule rule) {
        
        log.info("Updating allocation rule: {}", ruleId);
        
        try {
            if (!allocationRuleRepository.existsById(ruleId)) {
                return ResponseEntity.notFound().build();
            }
            
            rule.setId(ruleId);
            AllocationRule updatedRule = allocationRuleRepository.save(rule);
            return ResponseEntity.ok(updatedRule);
        } catch (Exception e) {
            log.error("Error updating allocation rule: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/rules/{ruleId}")
    @Operation(summary = "Delete allocation rule", description = "Delete an allocation rule")
    public ResponseEntity<Void> deleteAllocationRule(@PathVariable Long ruleId) {
        log.info("Deleting allocation rule: {}", ruleId);
        
        try {
            if (!allocationRuleRepository.existsById(ruleId)) {
                return ResponseEntity.notFound().build();
            }
            
            allocationRuleRepository.deleteById(ruleId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error deleting allocation rule: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/rules/active")
    @Operation(summary = "Get active allocation rules", description = "Retrieve only active allocation rules")
    public ResponseEntity<List<AllocationRule>> getActiveAllocationRules() {
        log.info("Retrieving active allocation rules");
        
        try {
            List<AllocationRule> rules = allocationRuleRepository.findByIsActiveTrueOrderByPriorityAsc();
            return ResponseEntity.ok(rules);
        } catch (Exception e) {
            log.error("Error retrieving active allocation rules: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check allocation service health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Allocation service is running");
    }

    @PostMapping("/process-daily-allocations")
    @Operation(summary = "Process daily allocations manually", description = "Manually trigger daily allocation processing for a specific date")
    public ResponseEntity<String> processDailyAllocationsManually(
            @RequestParam(required = false) String date) {
        
        log.info("Manually triggering daily allocation processing for date: {}", date);
        
        try {
            // Zaman penceresi kontrolü
            if (!timeWindowValidator.isWithinAllocationWindow()) {
                String infoMessage = "Tahsisat işleme sadece 10:00-12:30 saatleri arasında yapılabilir. " +
                                    "Şu anki saat: " + timeWindowValidator.getCurrentDateTime().toLocalTime();
                log.info("Allocation processing attempted outside of allowed time window: {}", infoMessage);
                return ResponseEntity.ok().body("TIME_RESTRICTION:" + infoMessage);
            }
            
            // Manuel olarak batch job'ı tetikle
            allocationBatchService.processDailyAllocations();
            return ResponseEntity.ok("Daily allocation processing completed successfully");
        } catch (Exception e) {
            log.error("Error during manual daily allocation processing: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }
}
