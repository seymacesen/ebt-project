package com.ebt.ebt_backendd.presentation.mapper;

import com.ebt.ebt_backendd.domain.model.User;
import com.ebt.ebt_backendd.presentation.dto.UserRequestDTO;
import com.ebt.ebt_backendd.presentation.dto.UserResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = {RoleMapper.class})
public interface UserMapper {
    
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "isEmailVerified", ignore = true)
    @Mapping(target = "lastLoginAt", ignore = true)
    @Mapping(target = "failedLoginAttempts", ignore = true)
    @Mapping(target = "accountLockedUntil", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "company", ignore = true)
    User toEntity(UserRequestDTO dto);
    
    @Mapping(target = "companyId", source = "company.id")
    @Mapping(target = "companyName", source = "company.name")
    @Mapping(target = "companyType", source = "company.companyType")
    @Mapping(target = "roles", source = "roles", qualifiedByName = "roleNames")
    @Mapping(target = "permissions", source = "roles", qualifiedByName = "permissionNames")
    UserResponseDTO toResponseDTO(User user);
    
    List<UserResponseDTO> toResponseDTOList(List<User> users);
    
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "isEmailVerified", ignore = true)
    @Mapping(target = "lastLoginAt", ignore = true)
    @Mapping(target = "failedLoginAttempts", ignore = true)
    @Mapping(target = "accountLockedUntil", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "company", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    void updateEntityFromDTO(UserRequestDTO dto, @MappingTarget User user);
}
