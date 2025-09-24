package com.ebt.ebt_backendd.domain.repository;

import com.ebt.ebt_backendd.domain.model.User;
import com.ebt.ebt_backendd.domain.model.UserStatus;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    List<User> findByStatusAndRoles_Name(UserStatus status, String roleName);
    
    User save(User user);
    
    Optional<User> findById(Long id);
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    List<User> findByCompanyId(Long companyId);
    
    List<User> findByStatus(UserStatus status);
    
    List<User> findByRoleName(String roleName);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    boolean existsById(Long id);
    
    void deleteById(Long id);
    
    List<User> findAll();
    
    // Find user by company and role
    Optional<User> findByCompanyAndRolesContaining(com.ebt.ebt_backendd.domain.model.Company company, com.ebt.ebt_backendd.domain.model.Role role);
}
