package com.ebt.ebt_backendd.application.service;

import com.ebt.ebt_backendd.domain.model.*;
import com.ebt.ebt_backendd.infrastructure.repository.AllocationRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AllocationService {

    private final AllocationRuleRepository allocationRuleRepository;

    /**
     * Evaluate capacity request and apply allocation rules
     */
    public AllocationResult evaluateCapacityRequest(CapacityRequest request) {
        log.info("Evaluating capacity request for location: {}, capacity: {}", 
                request.getLocation().getName(), request.getRequestedCapacity());

        // Check if capacity is available
        if (!isCapacityAvailable(request.getLocation(), request.getRequestedCapacity(), request.getRequestDate())) {
            return AllocationResult.builder()
                    .approved(false)
                    .reason("Insufficient capacity available for the requested date")
                    .build();
        }

        // Apply allocation rules
        List<AllocationRule> applicableRules = findApplicableRules(request);
        
        // Calculate pricing
        PricingCalculation pricing = calculatePricing(request, applicableRules);

        // Apply business rules
        AllocationResult result = applyBusinessRules(request, applicableRules, pricing);

        if (result.isApproved()) {
            // Update capacity request with pricing information
            updateCapacityRequestPricing(request, pricing);
        }

        return result;
    }

    /**
     * Check if capacity is available for the requested date
     */
    private boolean isCapacityAvailable(Location location, Double requestedCapacity, LocalDate requestDate) {
        // Get total capacity for the location
        BigDecimal maxCapacity = BigDecimal.valueOf(location.getMaxCapacity());
        
        // Get already allocated capacity for the date
        BigDecimal allocatedCapacity = getAlreadyAllocatedCapacity(location, requestDate);
        
        // Check if requested capacity can be accommodated
        BigDecimal availableCapacity = maxCapacity.subtract(allocatedCapacity);
        BigDecimal requested = BigDecimal.valueOf(requestedCapacity);
        
        return availableCapacity.compareTo(requested) >= 0;
    }

    /**
     * Get already allocated capacity for a specific date
     */
    private BigDecimal getAlreadyAllocatedCapacity(Location location, LocalDate requestDate) {
        // This would typically query the database for approved capacity requests
        // For now, return 0 as placeholder
        return BigDecimal.ZERO;
    }

    /**
     * Find applicable allocation rules for the request
     */
    private List<AllocationRule> findApplicableRules(CapacityRequest request) {
        BigDecimal requestedCapacity = BigDecimal.valueOf(request.getRequestedCapacity());
        
        return allocationRuleRepository.findActiveRulesByCapacityAndType(
                requestedCapacity, null);
    }

    /**
     * Calculate pricing based on capacity only
     */
    private PricingCalculation calculatePricing(CapacityRequest request, List<AllocationRule> rules) {
        BigDecimal requestedCapacity = BigDecimal.valueOf(request.getRequestedCapacity());
        
        // Simple capacity-based pricing (no location/seasonal differences)
        PricingCalculation pricing = calculateCapacityBasedPricing(requestedCapacity);
        
        log.info("Pricing calculated for {} m³: unitPrice={}, totalPrice={}, discount={}%, finalPrice={}", 
                requestedCapacity, pricing.getUnitPrice(), pricing.getTotalPrice(), 
                pricing.getDiscountPercentage(), pricing.getFinalPrice());
        
        return pricing;
    }
    
    /**
     * Calculate pricing based on capacity only
     */
    private PricingCalculation calculateCapacityBasedPricing(BigDecimal capacity) {
        BigDecimal unitPrice;
        BigDecimal discountPercentage;
        
        // Capacity-based pricing rules
        if (capacity.compareTo(BigDecimal.valueOf(1000)) <= 0) {
            // 0-1000 m³: 50 TL/m³, 0% discount
            unitPrice = BigDecimal.valueOf(50.00);
            discountPercentage = BigDecimal.ZERO;
        } else if (capacity.compareTo(BigDecimal.valueOf(5000)) <= 0) {
            // 1001-5000 m³: 45 TL/m³, 10% discount
            unitPrice = BigDecimal.valueOf(45.00);
            discountPercentage = BigDecimal.valueOf(10.00);
        } else if (capacity.compareTo(BigDecimal.valueOf(10000)) <= 0) {
            // 5001-10000 m³: 40 TL/m³, 20% discount
            unitPrice = BigDecimal.valueOf(40.00);
            discountPercentage = BigDecimal.valueOf(20.00);
        } else {
            // 10000+ m³: 35 TL/m³, 30% discount
            unitPrice = BigDecimal.valueOf(35.00);
            discountPercentage = BigDecimal.valueOf(30.00);
        }
        
        // Calculate amounts
        BigDecimal totalPrice = capacity.multiply(unitPrice);
        BigDecimal discountAmount = totalPrice.multiply(discountPercentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal finalPrice = totalPrice.subtract(discountAmount);
        
        return PricingCalculation.builder()
                .unitPrice(unitPrice)
                .totalPrice(totalPrice)
                .discountPercentage(discountPercentage)
                .discountAmount(discountAmount)
                .finalPrice(finalPrice)
                .build();
    }

    /**
     * Apply business rules to determine approval
     */
    private AllocationResult applyBusinessRules(CapacityRequest request, 
                                              List<AllocationRule> rules, 
                                              PricingCalculation pricing) {
        
        // Check advance booking rules
        if (!checkAdvanceBookingRules(request, rules)) {
            return AllocationResult.builder()
                    .approved(false)
                    .reason("Request does not meet advance booking requirements")
                    .build();
        }

        // Check capacity threshold rules
        if (!checkCapacityThresholdRules(request, rules)) {
            return AllocationResult.builder()
                    .approved(false)
                    .reason("Request does not meet capacity threshold requirements")
                    .build();
        }

        // All rules passed
        return AllocationResult.builder()
                .approved(true)
                .reason("Request approved")
                .pricing(pricing)
                .build();
    }

    /**
     * Check advance booking rules
     */
    private boolean checkAdvanceBookingRules(CapacityRequest request, List<AllocationRule> rules) {
        LocalDate requestDate = request.getRequestDate();
        LocalDate currentDate = LocalDate.now();
        long daysAhead = java.time.temporal.ChronoUnit.DAYS.between(currentDate, requestDate);

        for (AllocationRule rule : rules) {
            if (rule.getAdvanceBookingDays() != null && 
                daysAhead < rule.getAdvanceBookingDays()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Check capacity threshold rules
     */
    private boolean checkCapacityThresholdRules(CapacityRequest request, List<AllocationRule> rules) {
        BigDecimal requestedCapacity = BigDecimal.valueOf(request.getRequestedCapacity());

        for (AllocationRule rule : rules) {
            if (rule.getCapacityThreshold() != null && 
                requestedCapacity.compareTo(rule.getCapacityThreshold()) < 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Update capacity request with pricing information
     */
    private void updateCapacityRequestPricing(CapacityRequest request, PricingCalculation pricing) {
        request.setUnitPrice(pricing.getUnitPrice());
        request.setTotalPrice(pricing.getTotalPrice());
        request.setDiscountPercentage(pricing.getDiscountPercentage());
        request.setDiscountAmount(pricing.getDiscountAmount());
        request.setFinalPrice(pricing.getFinalPrice());
        request.setPricingNotes("Pricing calculated by allocation service");
    }

    // Inner classes for return values
    public static class AllocationResult {
        private boolean approved;
        private String reason;
        private PricingCalculation pricing;

        // Builder pattern
        public static AllocationResultBuilder builder() {
            return new AllocationResultBuilder();
        }

        // Getters and setters
        public boolean isApproved() { return approved; }
        public void setApproved(boolean approved) { this.approved = approved; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public PricingCalculation getPricing() { return pricing; }
        public void setPricing(PricingCalculation pricing) { this.pricing = pricing; }

        public static class AllocationResultBuilder {
            private AllocationResult result = new AllocationResult();

            public AllocationResultBuilder approved(boolean approved) {
                result.approved = approved;
                return this;
            }

            public AllocationResultBuilder reason(String reason) {
                result.reason = reason;
                return this;
            }

            public AllocationResultBuilder pricing(PricingCalculation pricing) {
                result.pricing = pricing;
                return this;
            }

            public AllocationResult build() {
                return result;
            }
        }
    }

    public static class PricingCalculation {
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private BigDecimal discountPercentage;
        private BigDecimal discountAmount;
        private BigDecimal finalPrice;

        // Builder pattern
        public static PricingCalculationBuilder builder() {
            return new PricingCalculationBuilder();
        }

        // Getters and setters
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public BigDecimal getTotalPrice() { return totalPrice; }
        public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
        public BigDecimal getDiscountPercentage() { return discountPercentage; }
        public void setDiscountPercentage(BigDecimal discountPercentage) { this.discountPercentage = discountPercentage; }
        public BigDecimal getDiscountAmount() { return discountAmount; }
        public void setDiscountAmount(BigDecimal discountAmount) { this.discountAmount = discountAmount; }
        public BigDecimal getFinalPrice() { return finalPrice; }
        public void setFinalPrice(BigDecimal finalPrice) { this.finalPrice = finalPrice; }

        public static class PricingCalculationBuilder {
            private PricingCalculation calculation = new PricingCalculation();

            public PricingCalculationBuilder unitPrice(BigDecimal unitPrice) {
                calculation.unitPrice = unitPrice;
                return this;
            }

            public PricingCalculationBuilder totalPrice(BigDecimal totalPrice) {
                calculation.totalPrice = totalPrice;
                return this;
            }

            public PricingCalculationBuilder discountPercentage(BigDecimal discountPercentage) {
                calculation.discountPercentage = discountPercentage;
                return this;
            }

            public PricingCalculationBuilder discountAmount(BigDecimal discountAmount) {
                calculation.discountAmount = discountAmount;
                return this;
            }

            public PricingCalculationBuilder finalPrice(BigDecimal finalPrice) {
                calculation.finalPrice = finalPrice;
                return this;
            }

            public PricingCalculation build() {
                return calculation;
            }
        }
    }
}

