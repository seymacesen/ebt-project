package com.ebt.ebt_backendd.domain.model;

public enum AllocationRuleType {
    CAPACITY_BASED,      // Kapasite bazlı kurallar
    TIME_BASED,          // Zaman bazlı kurallar
    PRIORITY_BASED,      // Öncelik bazlı kurallar
    PRICING_BASED,       // Fiyatlandırma bazlı kurallar
    COMPANY_TYPE_BASED,  // Şirket tipi bazlı kurallar
    LOCATION_BASED,      // Lokasyon bazlı kurallar
    SEASONAL,            // Mevsimsel kurallar
    SPECIAL_OFFER,       // Özel teklif kuralları
    BULK_DISCOUNT,       // Toplu indirim kuralları
    LOYALTY_BASED        // Sadakat bazlı kurallar
}

