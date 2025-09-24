package com.ebt.ebt_backendd.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "allocation_summaries",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"summary_date", "company_id"}, 
                           name = "uk_summary_date_company")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AllocationSummary extends BaseEntity {

    @Column(name = "summary_date", nullable = false)
    private LocalDate summaryDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "total_requests", nullable = false)
    private Integer totalRequests;

    @Column(name = "approved_requests", nullable = false)
    private Integer approvedRequests;

    @Column(name = "rejected_requests", nullable = false)
    private Integer rejectedRequests;

    @Column(name = "error_requests", nullable = false)
    private Integer errorRequests;

    @Column(name = "total_allocated_capacity", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAllocatedCapacity;

    @Column(name = "total_rejected_capacity", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalRejectedCapacity;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "total_discount_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalDiscountAmount;

    @Column(name = "final_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal finalAmount;

    @Column(name = "is_processed", nullable = false)
    private Boolean isProcessed;

    @Column(name = "processing_notes", length = 1000)
    private String processingNotes;

    @PrePersist
    @Override
    protected void onCreate() {
        super.onCreate();
        if (isProcessed == null) {
            isProcessed = false;
        }
        if (totalRequests == null) totalRequests = 0;
        if (approvedRequests == null) approvedRequests = 0;
        if (rejectedRequests == null) rejectedRequests = 0;
        if (errorRequests == null) errorRequests = 0;
        if (totalAllocatedCapacity == null) totalAllocatedCapacity = BigDecimal.ZERO;
        if (totalRejectedCapacity == null) totalRejectedCapacity = BigDecimal.ZERO;
        if (totalAmount == null) totalAmount = BigDecimal.ZERO;
        if (totalDiscountAmount == null) totalDiscountAmount = BigDecimal.ZERO;
        if (finalAmount == null) finalAmount = BigDecimal.ZERO;
    }
}
