package com.ebt.ebt_backendd.presentation.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {
    
    private Long id;
    
    private String username;
    
    private String email;
    
    private String firstName;
    
    private String lastName;
    
    private String phone;
    
    private String status;
    
    private Boolean isEmailVerified;
    
    private LocalDateTime lastLoginAt;
    
    private Integer failedLoginAttempts;
    
    private LocalDateTime accountLockedUntil;
    
    private Long companyId;
    
    private String companyName;
    
    private String companyType;
    
    private Set<String> roles;
    
    private Set<String> permissions;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
