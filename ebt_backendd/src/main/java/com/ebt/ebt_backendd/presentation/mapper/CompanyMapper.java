package com.ebt.ebt_backendd.presentation.mapper;

import com.ebt.ebt_backendd.domain.model.Company;
import com.ebt.ebt_backendd.presentation.dto.CompanyRequestDTO;
import com.ebt.ebt_backendd.presentation.dto.CompanyResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CompanyMapper {

    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "isVerified", ignore = true)
    Company toEntity(CompanyRequestDTO dto);

    CompanyResponseDTO toResponseDTO(Company entity);
}
