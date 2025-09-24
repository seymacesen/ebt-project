package com.ebt.ebt_backendd.domain.model;

public enum PricingType {
    FIXED_PRICE,        // Sabit fiyat
    PER_UNIT,           // Birim başına fiyat
    TIERED_PRICING,     // Kademeli fiyatlandırma
    VOLUME_DISCOUNT,    // Hacim indirimi
    TIME_BASED,         // Zaman bazlı fiyatlandırma
    SEASONAL,           // Mevsimsel fiyatlandırma
    DYNAMIC,            // Dinamik fiyatlandırma
    NEGOTIATED,         // Müzakere edilmiş fiyat
    AUCTION_BASED,      // Açık artırma bazlı
    SUBSCRIPTION        // Abonelik bazlı
}

