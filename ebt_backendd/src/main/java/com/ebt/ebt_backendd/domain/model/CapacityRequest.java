package com.ebt.ebt_backendd.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "capacity_requests", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"location_id", "request_date"}, 
                           name = "uk_location_request_date")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CapacityRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;  // Hangi nokta için başvuru

    @Column(nullable = false)
    private LocalDate requestDate;  // G+1 tarihi (server otomatik set eder)

    @Column(nullable = false)
    private Double requestedCapacity;  // Talep edilen kapasite miktarı

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CapacityRequestStatus status;  // PENDING, APPROVED, REJECTED

    @Column(nullable = true)
    private String approvedBy;  // Onaylayan CARRIER

    @Column(nullable = true)
    private LocalDateTime approvalDate;  // Onay tarihi

    // Fiyat bilgileri
    @Column(precision = 10, scale = 2)
    private BigDecimal unitPrice;  // Birim fiyat

    @Column(precision = 10, scale = 2)
    private BigDecimal totalPrice;  // Toplam fiyat

    @Column(precision = 5, scale = 2)
    private BigDecimal discountPercentage;  // İndirim yüzdesi

    @Column(precision = 10, scale = 2)
    private BigDecimal discountAmount;  // İndirim tutarı

    @Column(precision = 10, scale = 2)
    private BigDecimal finalPrice;  // Final fiyat (indirim sonrası)

    @Column(length = 500)
    private String pricingNotes;  // Fiyatlandırma notları

    @PrePersist
    @Override
    protected void onCreate() {
        super.onCreate();
        if (status == null) {
            status = CapacityRequestStatus.PENDING;  // Yeni başvuru PENDING olur
        }
        if (requestDate == null) {
            requestDate = LocalDate.now().plusDays(1);  // Otomatik G+1
        }
    }
}
