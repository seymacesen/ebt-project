package com.ebt.ebt_backendd.domain.model;

public enum UserRole {
    SUPER_ADMIN,      // System administrator
    CARRIER,          // Carrier company user
    SHIPPER           // Shipper company user (requires carrier approval)
}
