package com.ebt.ebt_backendd.domain.repository;

import com.ebt.ebt_backendd.domain.model.CapacityRequest;
import com.ebt.ebt_backendd.domain.model.CapacityRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CapacityRequestRepository extends JpaRepository<CapacityRequest, Long> {

    // Belirli bir nokta ve tarih için başvuru var mı kontrol et
    boolean existsByLocationIdAndRequestDate(Long locationId, LocalDate requestDate);

    // Duruma göre başvuruları listele
    List<CapacityRequest> findByStatus(CapacityRequestStatus status);

    // Şirkete göre başvuruları listele (Location üzerinden Company'ye erişim)
    List<CapacityRequest> findByLocationCompanyId(Long companyId);

    // Şirket ve duruma göre başvuruları listele
    List<CapacityRequest> findByLocationCompanyIdAndStatus(Long companyId, CapacityRequestStatus status);

    // Noktaya göre başvuruları listele
    List<CapacityRequest> findByLocationId(Long locationId);

    // Nokta ve duruma göre başvuruları listele
    List<CapacityRequest> findByLocationIdAndStatus(Long locationId, CapacityRequestStatus status);

    // Tarihe göre başvuruları listele
    List<CapacityRequest> findByRequestDate(LocalDate requestDate);

    // Tarih ve duruma göre başvuruları listele
    List<CapacityRequest> findByRequestDateAndStatus(LocalDate requestDate, CapacityRequestStatus status);

    // Onaylayan kişiye göre başvuruları listele
    List<CapacityRequest> findByApprovedBy(String approvedBy);

    // Duruma göre sıralı listeleme (onay bekleyenler için)
    List<CapacityRequest> findByStatusOrderByCreatedAtAsc(CapacityRequestStatus status);

    // Şirkete ait başvuru sayısını bul
    long countByLocationCompanyId(Long companyId);

    // Belirli bir nokta ve tarih için başvuru bul
    Optional<CapacityRequest> findByLocationIdAndRequestDate(Long locationId, LocalDate requestDate);

    // Durum ve tarihe göre başvuruları listele
    List<CapacityRequest> findByStatusAndRequestDate(CapacityRequestStatus status, LocalDate requestDate);
}
