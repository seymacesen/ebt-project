package com.ebt.ebt_backendd.presentation.dto;

import jakarta.validation.constraints.NotBlank;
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
public class LocationRequestDTO {

    @NotBlank(message = "Location name is required")
    private String name;  // Nokta adı (A Noktası, B Noktası vb.)

    @NotBlank(message = "Address is required")
    private String address;  // Adres bilgisi

    @NotNull(message = "Max capacity is required")
    @Positive(message = "Max capacity must be positive")
    private Double maxCapacity;  // Maximum ayrılabilir kapasite
}
