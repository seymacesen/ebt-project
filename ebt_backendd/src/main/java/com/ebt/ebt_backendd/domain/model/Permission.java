package com.ebt.ebt_backendd.domain.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "permissions", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"name"}, name = "uk_permission_name")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Permission extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100, unique = true)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "resource", nullable = false, length = 50)
    private String resource; // e.g., "capacity_request", "company", "user"

    @Column(name = "action", nullable = false, length = 50)
    private String action; // e.g., "CREATE", "READ", "UPDATE", "DELETE"

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "is_system_permission", nullable = false)
    @Builder.Default
    private Boolean isSystemPermission = false;

    @PrePersist
    @Override
    protected void onCreate() {
        super.onCreate();
        if (isActive == null) {
            isActive = true;
        }
        if (isSystemPermission == null) {
            isSystemPermission = false;
        }
    }

    // Helper method to get full permission name
    public String getFullPermissionName() {
        return resource + ":" + action;
    }
}
