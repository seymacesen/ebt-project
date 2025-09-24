package com.ebt.ebt_backendd.presentation.mapper;

import com.ebt.ebt_backendd.domain.model.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Named;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    
    @Named("roleNames")
    default Set<String> roleNames(Set<Role> roles) {
        if (roles == null) return null;
        return roles.stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
    }
    
    @Named("permissionNames")
    default Set<String> permissionNames(Set<Role> roles) {
        if (roles == null) return null;
        return roles.stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(permission -> permission.getFullPermissionName())
                .collect(Collectors.toSet());
    }
}
