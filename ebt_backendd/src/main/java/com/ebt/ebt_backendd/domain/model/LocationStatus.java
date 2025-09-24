package com.ebt.ebt_backendd.domain.model;

public enum LocationStatus {
    PENDING,    // Beklemede - Taşıtan oluşturdu, CARRIER onayını bekliyor
    APPROVED,   // Onaylandı - CARRIER onayladı, kapasite başvurusu yapılabilir
    REJECTED    // Reddedildi - CARRIER reddetti, tekrar başvuru yapılabilir
}

