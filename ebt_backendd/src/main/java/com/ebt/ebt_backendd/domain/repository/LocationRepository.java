package com.ebt.ebt_backendd.domain.repository;

import com.ebt.ebt_backendd.domain.model.Location;
import com.ebt.ebt_backendd.domain.model.LocationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {

    // Nokta adına göre bulma
    Optional<Location> findByName(String name);

    // Duruma göre noktaları listeleme
    List<Location> findByStatus(LocationStatus status);

    // Şirkete göre noktaları listeleme
    List<Location> findByCompanyId(Long companyId);

    // Şirket ve duruma göre noktaları listeleme
    List<Location> findByCompanyIdAndStatus(Long companyId, LocationStatus status);

    // Onaylayan kişiye göre noktaları listeleme
    List<Location> findByApprovedBy(String approvedBy);

    // Duruma göre sıralı listeleme (onay bekleyenler için)
    List<Location> findByStatusOrderByCreatedAtAsc(LocationStatus status);

    // Nokta adının var olup olmadığını kontrol etme
    boolean existsByName(String name);

    // Şirkete ait nokta sayısını bulma
    long countByCompanyId(Long companyId);
}

