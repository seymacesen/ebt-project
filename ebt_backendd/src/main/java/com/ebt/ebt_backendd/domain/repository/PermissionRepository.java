package com.ebt.ebt_backendd.domain.repository;

import com.ebt.ebt_backendd.domain.model.Permission;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface PermissionRepository {
    
    Permission save(Permission permission);
    
    Optional<Permission> findById(Long id);
    
    Optional<Permission> findByName(String name);
    
    List<Permission> findByNameIn(Set<String> names);
    
    List<Permission> findByResource(String resource);
    
    List<Permission> findByAction(String action);
    
    List<Permission> findByResourceAndAction(String resource, String action);
    
    List<Permission> findByIsActive(Boolean isActive);
    
    List<Permission> findByIsSystemPermission(Boolean isSystemPermission);
    
               boolean existsByName(String name);

           boolean existsById(Long id);

           void deleteById(Long id);
    
    List<Permission> findAll();
}
