package com.ebt.ebt_backendd.presentation.mapper;

import com.ebt.ebt_backendd.domain.model.CapacityRequest;
import com.ebt.ebt_backendd.presentation.dto.CapacityRequestRequestDTO;
import com.ebt.ebt_backendd.presentation.dto.CapacityRequestResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CapacityRequestMapper {

    @Mapping(target = "status", ignore = true)
    @Mapping(target = "approvedBy", ignore = true)
    @Mapping(target = "approvalDate", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "requestDate", ignore = true)  // Server otomatik set eder
    @Mapping(target = "unitPrice", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    @Mapping(target = "discountPercentage", ignore = true)
    @Mapping(target = "discountAmount", ignore = true)
    @Mapping(target = "finalPrice", ignore = true)
    @Mapping(target = "pricingNotes", ignore = true)
    CapacityRequest toEntity(CapacityRequestRequestDTO dto);

    @Mapping(target = "locationId", source = "location.id")
    @Mapping(target = "locationName", source = "location.name")
    @Mapping(target = "locationAddress", source = "location.address")
    @Mapping(target = "locationMaxCapacity", source = "location.maxCapacity")
    @Mapping(target = "companyId", source = "location.company.id")
    @Mapping(target = "companyName", source = "location.company.name")
    CapacityRequestResponseDTO toResponseDTO(CapacityRequest entity);
}
