package com.ebt.ebt_backendd.infrastructure.repository;

import com.ebt.ebt_backendd.domain.model.AllocationSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AllocationSummaryRepository extends JpaRepository<AllocationSummary, Long> {

    /**
     * Şirket ID ve tarih aralığına göre tahsisat özetlerini getirir
     */
    List<AllocationSummary> findByCompanyIdAndSummaryDateBetweenOrderBySummaryDateDesc(
            Long companyId, LocalDate startDate, LocalDate endDate);

    /**
     * Şirket ID'ye göre tahsisat özetlerini getirir
     */
    List<AllocationSummary> findByCompanyIdOrderBySummaryDateDesc(Long companyId);

    /**
     * Tarihe göre tahsisat özetlerini getirir
     */
    List<AllocationSummary> findBySummaryDateOrderByCompanyNameAsc(LocalDate date);

    /**
     * Belirli bir tarih aralığında tüm şirketlerin tahsisat özetlerini getirir
     */
    @Query("SELECT a FROM AllocationSummary a WHERE a.summaryDate BETWEEN :startDate AND :endDate ORDER BY a.company.name, a.summaryDate DESC")
    List<AllocationSummary> findByDateRangeOrderByCompanyAndDate(
            @Param("startDate") LocalDate startDate, 
            @Param("endDate") LocalDate endDate);

    /**
     * Şirket ID'ye göre işlenmiş tahsisat özetlerini getirir
     */
    List<AllocationSummary> findByCompanyIdAndIsProcessedTrueOrderBySummaryDateDesc(Long companyId);

    /**
     * Belirli bir tarihte işlenmiş tahsisat özetlerini getirir
     */
    List<AllocationSummary> findBySummaryDateAndIsProcessedTrueOrderByCompanyNameAsc(LocalDate date);

    /**
     * Şirket ID ve tarihe göre tahsisat özetlerini getirir
     */
    List<AllocationSummary> findBySummaryDateAndCompanyId(LocalDate date, Long companyId);

    /**
     * Tarih aralığına göre tahsisat özetlerini getirir
     */
    List<AllocationSummary> findBySummaryDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Şirket ID ve tarih aralığına göre tahsisat özetlerini getirir (eski method)
     */
    List<AllocationSummary> findByCompanyIdAndSummaryDateBetween(Long companyId, LocalDate startDate, LocalDate endDate);

    /**
     * Şirket ID'ye göre tahsisat özetlerini getirir (eski method)
     */
    List<AllocationSummary> findByCompanyId(Long companyId);

    /**
     * Tarihe göre tahsisat özetlerini getirir (eski method)
     */
    List<AllocationSummary> findBySummaryDate(LocalDate date);
}

