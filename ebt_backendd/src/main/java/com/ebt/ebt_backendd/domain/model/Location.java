package com.ebt.ebt_backendd.domain.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "locations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Location extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;  // Nokta adı (A Noktası, B Noktası vb.)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;  // Hangi SHIPPER şirketine ait

    @Column(nullable = false, length = 500)
    private String address;  // Adres bilgisi

    @Column(nullable = false)
    private Double maxCapacity;  // Maximum ayrılabilir kapasite

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LocationStatus status;  // PENDING, APPROVED, REJECTED

    @Column(nullable = true)
    private String approvedBy;  // Onaylayan CARRIER

    @Column(nullable = true)
    private LocalDateTime approvalDate;  // Onay tarihi

    @PrePersist
    @Override
    protected void onCreate() {
        super.onCreate();
        if (status == null) {
            status = LocationStatus.PENDING;  // Yeni oluşturulan nokta PENDING olur
        }
    }
}
