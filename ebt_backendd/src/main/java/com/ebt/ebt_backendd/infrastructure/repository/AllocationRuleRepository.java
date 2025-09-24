package com.ebt.ebt_backendd.infrastructure.repository;

import com.ebt.ebt_backendd.domain.model.AllocationRule;
import com.ebt.ebt_backendd.domain.model.AllocationRuleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface AllocationRuleRepository extends JpaRepository<AllocationRule, Long> {

    List<AllocationRule> findByIsActiveTrueOrderByPriorityAsc();

    List<AllocationRule> findByRuleTypeAndIsActiveTrue(AllocationRuleType ruleType);

    List<AllocationRule> findByIsActiveTrueAndMinCapacityLessThanEqualAndMaxCapacityGreaterThanEqual(
            BigDecimal requestedCapacity, BigDecimal requestedCapacity2);

    @Query("SELECT ar FROM AllocationRule ar WHERE ar.isActive = true " +
           "AND (:capacity IS NULL OR (ar.minCapacity <= :capacity AND ar.maxCapacity >= :capacity)) " +
           "AND (:ruleType IS NULL OR ar.ruleType = :ruleType) " +
           "ORDER BY ar.priority ASC")
    List<AllocationRule> findActiveRulesByCapacityAndType(
            @Param("capacity") BigDecimal capacity,
            @Param("ruleType") AllocationRuleType ruleType);

    @Query("SELECT ar FROM AllocationRule ar WHERE ar.isActive = true " +
           "AND ar.advanceBookingDays <= :daysAhead " +
           "ORDER BY ar.priority ASC")
    List<AllocationRule> findActiveRulesByAdvanceBookingDays(@Param("daysAhead") Integer daysAhead);
}

