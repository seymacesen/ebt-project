package com.ebt.ebt_backendd.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "allocation_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AllocationRule extends BaseEntity {

    @Column(name = "rule_name", nullable = false, unique = true)
    private String ruleName;

    @Column(name = "description", length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false)
    private AllocationRuleType ruleType;

    @Column(name = "priority", nullable = false)
    private Integer priority; // 1 = Highest priority

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "min_capacity")
    private BigDecimal minCapacity;

    @Column(name = "max_capacity")
    private BigDecimal maxCapacity;

    @Column(name = "capacity_threshold")
    private BigDecimal capacityThreshold;

    @Column(name = "price_multiplier", precision = 10, scale = 4)
    @Builder.Default
    private BigDecimal priceMultiplier = BigDecimal.ONE;

    @Column(name = "fixed_price", precision = 10, scale = 2)
    private BigDecimal fixedPrice;

    @Column(name = "discount_percentage", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal discountPercentage = BigDecimal.ZERO;

    @Column(name = "advance_booking_days")
    private Integer advanceBookingDays;

    @Column(name = "max_booking_days")
    private Integer maxBookingDays;

    @Column(name = "cancellation_policy", length = 500)
    private String cancellationPolicy;

    @Column(name = "special_conditions", length = 1000)
    private String specialConditions;
}

