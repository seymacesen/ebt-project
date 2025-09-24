package com.ebt.ebt_backendd.presentation.controller;

import com.ebt.ebt_backendd.domain.model.Permission;
import com.ebt.ebt_backendd.domain.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import com.ebt.ebt_backendd.infrastructure.config.FeatureFlags;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionRepository permissionRepository;
    @Autowired private FeatureFlags featureFlags;

    @GetMapping
    public ResponseEntity<List<Permission>> getAllPermissions() {
        log.info("Getting all permissions");
        List<Permission> permissions = permissionRepository.findAll();
        return ResponseEntity.ok(permissions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Permission> getPermissionById(@PathVariable Long id) {
        log.info("Getting permission by ID: {}", id);
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found with id: " + id));
        return ResponseEntity.ok(permission);
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<Permission> getPermissionByName(@PathVariable String name) {
        log.info("Getting permission by name: {}", name);
        Permission permission = permissionRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Permission not found with name: " + name));
        return ResponseEntity.ok(permission);
    }

    @GetMapping("/resource/{resource}")
    public ResponseEntity<List<Permission>> getPermissionsByResource(@PathVariable String resource) {
        log.info("Getting permissions by resource: {}", resource);
        List<Permission> permissions = permissionRepository.findByResource(resource);
        return ResponseEntity.ok(permissions);
    }

    @GetMapping("/action/{action}")
    public ResponseEntity<List<Permission>> getPermissionsByAction(@PathVariable String action) {
        log.info("Getting permissions by action: {}", action);
        List<Permission> permissions = permissionRepository.findByAction(action);
        return ResponseEntity.ok(permissions);
    }

    @GetMapping("/resource/{resource}/action/{action}")
    public ResponseEntity<List<Permission>> getPermissionsByResourceAndAction(
            @PathVariable String resource, @PathVariable String action) {
        log.info("Getting permissions by resource: {} and action: {}", resource, action);
        List<Permission> permissions = permissionRepository.findByResourceAndAction(resource, action);
        return ResponseEntity.ok(permissions);
    }

    @GetMapping("/active")
    public ResponseEntity<List<Permission>> getActivePermissions() {
        log.info("Getting active permissions");
        List<Permission> permissions = permissionRepository.findByIsActive(true);
        return ResponseEntity.ok(permissions);
    }

    @GetMapping("/system")
    public ResponseEntity<List<Permission>> getSystemPermissions() {
        log.info("Getting system permissions");
        List<Permission> permissions = permissionRepository.findByIsSystemPermission(true);
        return ResponseEntity.ok(permissions);
    }

    @PostMapping
    @PreAuthorize("hasRole('CARRIER')")
    public ResponseEntity<Permission> createPermission(@RequestBody Permission permission) {
        if (!featureFlags.isAdminWriteEnabled()) {
            return ResponseEntity.status(403).build();
        }
        log.info("Creating new permission: {}", permission.getName());
        Permission createdPermission = permissionRepository.save(permission);
        return ResponseEntity.ok(createdPermission);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CARRIER')")
    public ResponseEntity<Permission> updatePermission(@PathVariable Long id, @RequestBody Permission permission) {
        if (!featureFlags.isAdminWriteEnabled()) {
            return ResponseEntity.status(403).build();
        }
        log.info("Updating permission with ID: {}", id);
        if (!permissionRepository.existsById(id)) {
            throw new RuntimeException("Permission not found with id: " + id);
        }
        permission.setId(id);
        Permission updatedPermission = permissionRepository.save(permission);
        return ResponseEntity.ok(updatedPermission);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CARRIER')")
    public ResponseEntity<Void> deletePermission(@PathVariable Long id) {
        if (!featureFlags.isAdminWriteEnabled()) {
            return ResponseEntity.status(403).build();
        }
        log.info("Deleting permission with ID: {}", id);
        permissionRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
