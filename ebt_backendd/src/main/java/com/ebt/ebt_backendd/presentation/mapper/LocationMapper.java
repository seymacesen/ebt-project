package com.ebt.ebt_backendd.presentation.mapper;

import com.ebt.ebt_backendd.domain.model.Location;
import com.ebt.ebt_backendd.presentation.dto.LocationRequestDTO;
import com.ebt.ebt_backendd.presentation.dto.LocationResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LocationMapper {

    @Mapping(target = "status", ignore = true)
    @Mapping(target = "approvedBy", ignore = true)
    @Mapping(target = "approvalDate", ignore = true)
    @Mapping(target = "company", ignore = true)
    Location toEntity(LocationRequestDTO dto);

    @Mapping(target = "companyId", source = "company.id")
    @Mapping(target = "companyName", source = "company.name")
    LocationResponseDTO toResponseDTO(Location entity);
}
