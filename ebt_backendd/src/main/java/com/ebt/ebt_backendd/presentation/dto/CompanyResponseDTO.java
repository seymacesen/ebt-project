package com.ebt.ebt_backendd.presentation.dto;

import com.ebt.ebt_backendd.domain.model.CompanyType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyResponseDTO {

    private Long id;
    private String name;
    private String description;
    private CompanyType companyType;
    private String address;
    private String phone;
    private String email;
    private Boolean isActive;
    private Boolean isVerified;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
