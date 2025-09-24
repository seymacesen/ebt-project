package com.ebt.ebt_backendd.infrastructure.repository;

import com.ebt.ebt_backendd.domain.model.Role;
import com.ebt.ebt_backendd.domain.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
public class RoleRepositoryImpl implements RoleRepository {

    private final RoleJpaRepository roleJpaRepository;

    @Override
    public Role save(Role role) {
        return roleJpaRepository.save(role);
    }

    @Override
    public Optional<Role> findById(Long id) {
        return roleJpaRepository.findById(id);
    }

    @Override
    public Optional<Role> findByName(String name) {
        return roleJpaRepository.findByName(name);
    }

    @Override
    public List<Role> findByNameIn(Set<String> names) {
        return roleJpaRepository.findByNameIn(names);
    }

    @Override
    public List<Role> findByIsActive(Boolean isActive) {
        return roleJpaRepository.findByIsActive(isActive);
    }

    @Override
    public List<Role> findByIsSystemRole(Boolean isSystemRole) {
        return roleJpaRepository.findByIsSystemRole(isSystemRole);
    }

    @Override
    public boolean existsByName(String name) {
        return roleJpaRepository.existsByName(name);
    }

    @Override
    public boolean existsById(Long id) {
        return roleJpaRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        roleJpaRepository.deleteById(id);
    }

    @Override
    public List<Role> findAll() {
        return roleJpaRepository.findAll();
    }
}
