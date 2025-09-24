package com.ebt.ebt_backendd.presentation.dto;

import com.ebt.ebt_backendd.domain.model.LocationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationResponseDTO {

    private Long id;
    private String name;  // Nokta adı
    private String address;  // Adres bilgisi
    private Double maxCapacity;  // Maximum kapasite
    private LocationStatus status;  // PENDING, APPROVED, REJECTED
    private String approvedBy;  // Onaylayan CARRIER
    private LocalDateTime approvalDate;  // Onay tarihi
    private LocalDateTime createdAt;  // Oluşturulma tarihi
    private LocalDateTime updatedAt;  // Güncellenme tarihi

    // Şirket bilgileri
    private Long companyId;  // Hangi şirkete ait
    private String companyName;  // Şirket adı
}

