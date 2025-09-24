package com.ebt.ebt_backendd.infrastructure.repository;

import com.ebt.ebt_backendd.domain.model.Permission;
import com.ebt.ebt_backendd.domain.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
public class PermissionRepositoryImpl implements PermissionRepository {

    private final PermissionJpaRepository permissionJpaRepository;

    @Override
    public Permission save(Permission permission) {
        return permissionJpaRepository.save(permission);
    }

    @Override
    public Optional<Permission> findById(Long id) {
        return permissionJpaRepository.findById(id);
    }

    @Override
    public Optional<Permission> findByName(String name) {
        return permissionJpaRepository.findByName(name);
    }

    @Override
    public List<Permission> findByNameIn(Set<String> names) {
        return permissionJpaRepository.findByNameIn(names);
    }

    @Override
    public List<Permission> findByResource(String resource) {
        return permissionJpaRepository.findByResource(resource);
    }

    @Override
    public List<Permission> findByAction(String action) {
        return permissionJpaRepository.findByAction(action);
    }

    @Override
    public List<Permission> findByResourceAndAction(String resource, String action) {
        return permissionJpaRepository.findByResourceAndAction(resource, action);
    }

    @Override
    public List<Permission> findByIsActive(Boolean isActive) {
        return permissionJpaRepository.findByIsActive(isActive);
    }

    @Override
    public List<Permission> findByIsSystemPermission(Boolean isSystemPermission) {
        return permissionJpaRepository.findByIsSystemPermission(isSystemPermission);
    }

    @Override
    public boolean existsByName(String name) {
        return permissionJpaRepository.existsByName(name);
    }

    @Override
    public boolean existsById(Long id) {
        return permissionJpaRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        permissionJpaRepository.deleteById(id);
    }

    @Override
    public List<Permission> findAll() {
        return permissionJpaRepository.findAll();
    }
}
