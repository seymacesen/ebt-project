package com.ebt.ebt_backendd.infrastructure.repository;

import com.ebt.ebt_backendd.domain.model.Invoice;
import com.ebt.ebt_backendd.domain.model.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    List<Invoice> findByCompanyIdOrderByInvoiceDateDesc(Long companyId);

    List<Invoice> findByLocationIdOrderByInvoiceDateDesc(Long locationId);

    List<Invoice> findByStatus(InvoiceStatus status);

    List<Invoice> findByCompanyIdAndStatus(Long companyId, InvoiceStatus status);

    List<Invoice> findByDueDateBeforeAndStatusNot(LocalDate dueDate, InvoiceStatus status);

    @Query("SELECT i FROM Invoice i WHERE i.company.id = :companyId " +
           "AND i.invoiceDate BETWEEN :startDate AND :endDate " +
           "ORDER BY i.invoiceDate DESC")
    List<Invoice> findByCompanyIdAndDateRange(
            @Param("companyId") Long companyId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT i FROM Invoice i WHERE i.status = :status " +
           "AND i.dueDate < :currentDate " +
           "ORDER BY i.dueDate ASC")
    List<Invoice> findOverdueInvoices(
            @Param("status") InvoiceStatus status,
            @Param("currentDate") LocalDate currentDate);

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.company.id = :companyId " +
           "AND i.status = :status")
    Long countByCompanyIdAndStatus(
            @Param("companyId") Long companyId,
            @Param("status") InvoiceStatus status);

    @Query("SELECT SUM(i.totalAmount) FROM Invoice i WHERE i.company.id = :companyId " +
           "AND i.status = :status")
    Double sumTotalAmountByCompanyIdAndStatus(
            @Param("companyId") Long companyId,
            @Param("status") InvoiceStatus status);

    @Query("SELECT i FROM Invoice i WHERE i.company.id = :companyId " +
           "AND i.status != :status " +
           "AND i.dueDate < :dueDate " +
           "ORDER BY i.dueDate ASC")
    List<Invoice> findByCompanyIdAndStatusNotAndDueDateBefore(
            @Param("companyId") Long companyId,
            @Param("status") InvoiceStatus status,
            @Param("dueDate") LocalDate dueDate);

    @Query("SELECT i FROM Invoice i WHERE i.company.id = :companyId " +
           "ORDER BY i.invoiceDate DESC")
    List<Invoice> findByCompanyId(@Param("companyId") Long companyId);
}

