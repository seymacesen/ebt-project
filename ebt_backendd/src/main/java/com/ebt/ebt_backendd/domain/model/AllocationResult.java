package com.ebt.ebt_backendd.domain.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AllocationResult {
    private boolean approved;
    private String reason;
    private PricingCalculation pricing;

    @Data
    @Builder
    public static class PricingCalculation {
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private BigDecimal discountPercentage;
        private BigDecimal discountAmount;
        private BigDecimal finalPrice;
    }
}
