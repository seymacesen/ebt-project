package com.ebt.ebt_backendd.domain.model;

public enum InvoiceStatus {
    DRAFT,          // Taslak
    SENT,           // Gönderildi
    VIEWED,         // Görüntülendi
    PARTIAL_PAID,   // Kısmen ödendi
    PAID,           // Ödendi
    OVERDUE,        // Vadesi geçti
    CANCELLED,      // İptal edildi
    DISPUTED,       // İtiraz edildi
    REFUNDED        // İade edildi
}

