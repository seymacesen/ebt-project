package com.ebt.ebt_backendd.presentation.dto;

import com.ebt.ebt_backendd.domain.model.CapacityRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CapacityRequestResponseDTO {
    
    private Long id;
    private LocalDate requestDate;  // G+1 tarihi (server'dan)
    private Double requestedCapacity;
    private CapacityRequestStatus status;
    private String approvedBy;
    private LocalDateTime approvalDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Location bilgileri (convenience için)
    private Long locationId;
    private String locationName;
    private String locationAddress;
    private Double locationMaxCapacity;
    
    // Company bilgileri (convenience için)
    private Long companyId;
    private String companyName;
    
    // Pricing bilgileri
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private BigDecimal discountPercentage;
    private BigDecimal discountAmount;
    private BigDecimal finalPrice;
    private String pricingNotes;
}
