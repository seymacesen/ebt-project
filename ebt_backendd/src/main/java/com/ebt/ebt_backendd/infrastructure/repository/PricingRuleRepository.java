package com.ebt.ebt_backendd.infrastructure.repository;

import com.ebt.ebt_backendd.domain.model.PricingRule;
import com.ebt.ebt_backendd.domain.model.PricingType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {

    List<PricingRule> findByIsActiveTrueAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
            LocalDate currentDate, LocalDate currentDate2);

    List<PricingRule> findByLocationIdAndIsActiveTrueAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
            Long locationId, LocalDate currentDate, LocalDate currentDate2);

    List<PricingRule> findByCompanyIdAndIsActiveTrueAndValidFromLessThanEqualAndValidUntilGreaterThanEqual(
            Long companyId, LocalDate currentDate, LocalDate currentDate2);

    List<PricingRule> findByPricingTypeAndIsActiveTrue(PricingType pricingType);

    @Query("SELECT pr FROM PricingRule pr WHERE pr.isActive = true " +
           "AND pr.validFrom <= :currentDate " +
           "AND (pr.validUntil IS NULL OR pr.validUntil >= :currentDate) " +
           "AND (:locationId IS NULL OR pr.location.id = :locationId) " +
           "AND (:companyId IS NULL OR pr.company.id = :companyId) " +
           "AND (:pricingType IS NULL OR pr.pricingType = :pricingType) " +
           "AND (:quantity IS NULL OR (pr.minQuantity <= :quantity AND (pr.maxQuantity IS NULL OR pr.maxQuantity >= :quantity)))")
    List<PricingRule> findActivePricingRules(
            @Param("currentDate") LocalDate currentDate,
            @Param("locationId") Long locationId,
            @Param("companyId") Long companyId,
            @Param("pricingType") PricingType pricingType,
            @Param("quantity") BigDecimal quantity);

    @Query("SELECT pr FROM PricingRule pr WHERE pr.isActive = true " +
           "AND pr.validFrom <= :currentDate " +
           "AND (pr.validUntil IS NULL OR pr.validUntil >= :currentDate) " +
           "AND pr.location.id = :locationId " +
           "AND pr.minQuantity <= :quantity " +
           "AND (pr.maxQuantity IS NULL OR pr.maxQuantity >= :quantity) " +
           "ORDER BY pr.basePrice ASC")
    List<PricingRule> findBestPricingForLocationAndQuantity(
            @Param("currentDate") LocalDate currentDate,
            @Param("locationId") Long locationId,
            @Param("quantity") BigDecimal quantity);
}

