package com.ebt.ebt_backendd.domain.model;

public enum UserStatus {
    ACTIVE,           // User is active and can use the system
    INACTIVE,         // User is inactive (disabled by admin)
    PENDING,          // User registered but email not verified
    SUSPENDED,        // User temporarily suspended
    LOCKED,           // User account locked due to failed login attempts
    DELETED           // User account deleted (soft delete)
}
