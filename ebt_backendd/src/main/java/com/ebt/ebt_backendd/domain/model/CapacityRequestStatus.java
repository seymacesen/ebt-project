package com.ebt.ebt_backendd.domain.model;

public enum CapacityRequestStatus {
    PENDING,    // Beklemede - SHIPPER oluşturdu, CARRIER onayını bekliyor
    APPROVED,   // Onaylandı - CARRIER onayladı, tahsisat yapılabilir
    REJECTED,   // Reddedildi - CARRIER reddetti, tekrar başvuru yapılabilir
    ERROR       // Hata - İşlem sırasında bir hata oluştu
}
