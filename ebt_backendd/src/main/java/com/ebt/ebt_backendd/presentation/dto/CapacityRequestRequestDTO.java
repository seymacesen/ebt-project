package com.ebt.ebt_backendd.presentation.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CapacityRequestRequestDTO {

    @NotNull(message = "Requested capacity is required")
    @Positive(message = "Requested capacity must be positive")
    private Double requestedCapacity;  // Talep edilen kapasite miktarı
    
    // Not: requestDate server tarafından otomatik G+1 olarak set edilir
}
