package com.ebt.ebt_backendd.infrastructure.repository;

import com.ebt.ebt_backendd.domain.model.User;
import com.ebt.ebt_backendd.domain.model.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserJpaRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    List<User> findByCompanyId(Long companyId);
    
    List<User> findByStatus(UserStatus status);
    
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") String roleName);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    @Query("SELECT u FROM User u JOIN u.roles r WHERE u.status = :status AND r.name = :roleName")
    List<User> findByStatusAndRoles_Name(@Param("status") UserStatus status, @Param("roleName") String roleName);
    
    @Query("SELECT u FROM User u JOIN u.roles r WHERE u.company = :company AND r = :role")
    Optional<User> findByCompanyAndRolesContaining(@Param("company") com.ebt.ebt_backendd.domain.model.Company company, @Param("role") com.ebt.ebt_backendd.domain.model.Role role);
}
