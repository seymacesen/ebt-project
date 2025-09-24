package com.ebt.ebt_backendd.presentation.controller;

import com.ebt.ebt_backendd.domain.model.Role;
import com.ebt.ebt_backendd.domain.repository.RoleRepository;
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
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleRepository roleRepository;
    @Autowired private FeatureFlags featureFlags;

    @GetMapping
    public ResponseEntity<List<Role>> getAllRoles() {
        log.info("Getting all roles");
        List<Role> roles = roleRepository.findAll();
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Role> getRoleById(@PathVariable Long id) {
        log.info("Getting role by ID: {}", id);
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with id: " + id));
        return ResponseEntity.ok(role);
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<Role> getRoleByName(@PathVariable String name) {
        log.info("Getting role by name: {}", name);
        Role role = roleRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Role not found with name: " + name));
        return ResponseEntity.ok(role);
    }

    @GetMapping("/active")
    public ResponseEntity<List<Role>> getActiveRoles() {
        log.info("Getting active roles");
        List<Role> roles = roleRepository.findByIsActive(true);
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/system")
    public ResponseEntity<List<Role>> getSystemRoles() {
        log.info("Getting system roles");
        List<Role> roles = roleRepository.findByIsSystemRole(true);
        return ResponseEntity.ok(roles);
    }

    @PostMapping
    @PreAuthorize("hasRole('CARRIER')")
    public ResponseEntity<Role> createRole(@RequestBody Role role) {
        if (!featureFlags.isAdminWriteEnabled()) {
            return ResponseEntity.status(403).build();
        }
        log.info("Creating new role: {}", role.getName());
        Role createdRole = roleRepository.save(role);
        return ResponseEntity.ok(createdRole);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CARRIER')")
    public ResponseEntity<Role> updateRole(@PathVariable Long id, @RequestBody Role role) {
        if (!featureFlags.isAdminWriteEnabled()) {
            return ResponseEntity.status(403).build();
        }
        log.info("Updating role with ID: {}", id);
        if (!roleRepository.existsById(id)) {
            throw new RuntimeException("Role not found with id: " + id);
        }
        role.setId(id);
        Role updatedRole = roleRepository.save(role);
        return ResponseEntity.ok(updatedRole);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CARRIER')")
    public ResponseEntity<Void> deleteRole(@PathVariable Long id) {
        if (!featureFlags.isAdminWriteEnabled()) {
            return ResponseEntity.status(403).build();
        }
        log.info("Deleting role with ID: {}", id);
        roleRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
