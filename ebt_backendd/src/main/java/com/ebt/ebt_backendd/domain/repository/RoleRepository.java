package com.ebt.ebt_backendd.domain.repository;

import com.ebt.ebt_backendd.domain.model.Role;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface RoleRepository {
    
    Role save(Role role);
    
    Optional<Role> findById(Long id);
    
    Optional<Role> findByName(String name);
    
    List<Role> findByNameIn(Set<String> names);
    
    List<Role> findByIsActive(Boolean isActive);
    
    List<Role> findByIsSystemRole(Boolean isSystemRole);
    
               boolean existsByName(String name);

           boolean existsById(Long id);

           void deleteById(Long id);
    
    List<Role> findAll();
}
