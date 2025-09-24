package com.ebt.ebt_backendd.infrastructure.repository;

import com.ebt.ebt_backendd.domain.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface RoleJpaRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);

    List<Role> findByNameIn(Set<String> names);

    List<Role> findByIsActive(Boolean isActive);

    List<Role> findByIsSystemRole(Boolean isSystemRole);

    boolean existsByName(String name);
}
