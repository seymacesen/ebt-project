package com.ebt.ebt_backendd.application.service;

import com.ebt.ebt_backendd.domain.model.AllocationSummary;
import com.ebt.ebt_backendd.infrastructure.repository.AllocationSummaryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AllocationSummaryService {

    private final AllocationSummaryRepository allocationSummaryRepository;

    /**
     * Belirtilen şirket ve tarih aralığı için tahsisat özetlerini getirir
     */
    public List<AllocationSummary> getAllocationSummariesByCompanyAndDateRange(
            Long companyId, LocalDate startDate, LocalDate endDate) {
        
        log.info("Tahsisat özetleri getiriliyor. CompanyId: {}, StartDate: {}, EndDate: {}", 
                companyId, startDate, endDate);
        
        try {
            List<AllocationSummary> summaries = allocationSummaryRepository
                    .findByCompanyIdAndSummaryDateBetweenOrderBySummaryDateDesc(companyId, startDate, endDate);
            
            log.info("{} adet tahsisat özeti bulundu", summaries.size());
            return summaries;
            
        } catch (Exception e) {
            log.error("Tahsisat özetleri getirilirken hata: {}", e.getMessage(), e);
            return List.of();
        }
    }

    /**
     * Belirtilen şirket için tüm tahsisat özetlerini getirir
     */
    public List<AllocationSummary> getAllocationSummariesByCompany(Long companyId) {
        log.info("Şirket için tüm tahsisat özetleri getiriliyor. CompanyId: {}", companyId);
        
        try {
            List<AllocationSummary> summaries = allocationSummaryRepository
                    .findByCompanyIdOrderBySummaryDateDesc(companyId);
            
            log.info("{} adet tahsisat özeti bulundu", summaries.size());
            return summaries;
            
        } catch (Exception e) {
            log.error("Tahsisat özetleri getirilirken hata: {}", e.getMessage(), e);
            return List.of();
        }
    }

    /**
     * Belirtilen tarih için tüm şirketlerin tahsisat özetlerini getirir
     */
    public List<AllocationSummary> getAllocationSummariesByDate(LocalDate date) {
        log.info("Tarih için tahsisat özetleri getiriliyor. Date: {}", date);
        
        try {
            List<AllocationSummary> summaries = allocationSummaryRepository
                    .findBySummaryDateOrderByCompanyNameAsc(date);
            
            log.info("{} adet tahsisat özeti bulundu", summaries.size());
            return summaries;
            
        } catch (Exception e) {
            log.error("Tarih için tahsisat özetleri getirilirken hata: {}", e.getMessage(), e);
            return List.of();
        }
    }
}

