package com.ebt.ebt_backendd.interfaces.controller;

import com.ebt.ebt_backendd.application.service.InvoiceService;
import com.ebt.ebt_backendd.domain.model.Invoice;
import com.ebt.ebt_backendd.domain.model.InvoiceStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/my/invoices")
@RequiredArgsConstructor
@Slf4j
public class MyInvoiceController {

    private final InvoiceService invoiceService;

    // Reuse lightweight DTO from InvoiceController to avoid lazy serialization
    public record InvoiceDTO(Long id, String invoiceNumber, String status, String currency,
                             String invoiceDate, String dueDate,
                             java.math.BigDecimal subtotal, java.math.BigDecimal taxAmount, java.math.BigDecimal discountAmount,
                             java.math.BigDecimal totalAmount, java.math.BigDecimal paidAmount,
                             Long companyId, Long locationId, String notes) {}

    private InvoiceDTO toDto(Invoice inv) {
        return new InvoiceDTO(
                inv.getId(),
                inv.getInvoiceNumber(),
                inv.getStatus() != null ? inv.getStatus().name() : null,
                inv.getCurrency(),
                inv.getInvoiceDate() != null ? inv.getInvoiceDate().toString() : null,
                inv.getDueDate() != null ? inv.getDueDate().toString() : null,
                inv.getSubtotal(),
                inv.getTaxAmount(),
                inv.getDiscountAmount(),
                inv.getTotalAmount(),
                inv.getPaidAmount(),
                inv.getCompany() != null ? inv.getCompany().getId() : null,
                inv.getLocation() != null ? inv.getLocation().getId() : null,
                inv.getNotes()
        );
    }

    private Long getCurrentCompanyIdOrForbidden() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof com.ebt.ebt_backendd.domain.model.User u) || u.getCompany() == null) {
            throw new org.springframework.security.access.AccessDeniedException("No company bound to current user");
        }
        return u.getCompany().getId();
    }

    @GetMapping
    public ResponseEntity<List<InvoiceDTO>> listMyInvoices(@RequestParam(required = false) InvoiceStatus status) {
        Long companyId = getCurrentCompanyIdOrForbidden();
        List<Invoice> invoices = (status == null)
                ? invoiceService.getInvoicesByCompany(companyId)
                : invoiceService.getInvoicesByStatus(status).stream()
                    .filter(inv -> inv.getCompany() != null && companyId.equals(inv.getCompany().getId()))
                    .collect(Collectors.toList());
        return ResponseEntity.ok(invoices.stream().map(this::toDto).collect(Collectors.toList()));
    }

    @GetMapping("/{invoiceId}")
    public ResponseEntity<InvoiceDTO> getMyInvoice(@PathVariable Long invoiceId) {
        Long companyId = getCurrentCompanyIdOrForbidden();
        Invoice invoice = invoiceService.getInvoiceById(invoiceId);
        if (invoice.getCompany() == null || !companyId.equals(invoice.getCompany().getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Invoice does not belong to your company");
        }
        return ResponseEntity.ok(toDto(invoice));
    }

    @PostMapping("/{invoiceId}/payment")
    public ResponseEntity<InvoiceDTO> payMyInvoice(
            @PathVariable Long invoiceId,
            @RequestParam BigDecimal amount,
            @RequestParam(required = false) String paymentMethod) {
        Long companyId = getCurrentCompanyIdOrForbidden();
        Invoice invoice = invoiceService.getInvoiceById(invoiceId);
        if (invoice.getCompany() == null || !companyId.equals(invoice.getCompany().getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Invoice does not belong to your company");
        }
        Invoice updated = invoiceService.recordPayment(invoiceId, amount, paymentMethod);
        return ResponseEntity.ok(toDto(updated));
    }

    @PostMapping("/{invoiceId}/payment-plan")
    public ResponseEntity<InvoiceDTO> createPaymentPlan(
            @PathVariable Long invoiceId,
            @RequestParam int numberOfInstallments,
            @RequestParam int daysBetweenInstallments) {
        Long companyId = getCurrentCompanyIdOrForbidden();
        Invoice invoice = invoiceService.getInvoiceById(invoiceId);
        if (invoice.getCompany() == null || !companyId.equals(invoice.getCompany().getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Invoice does not belong to your company");
        }
        Invoice updated = invoiceService.createPaymentPlan(invoiceId, numberOfInstallments, daysBetweenInstallments);
        return ResponseEntity.ok(toDto(updated));
    }

    @PostMapping("/{invoiceId}/extend-due-date")
    public ResponseEntity<InvoiceDTO> extendDueDate(
            @PathVariable Long invoiceId,
            @RequestParam int additionalDays) {
        Long companyId = getCurrentCompanyIdOrForbidden();
        Invoice invoice = invoiceService.getInvoiceById(invoiceId);
        if (invoice.getCompany() == null || !companyId.equals(invoice.getCompany().getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Invoice does not belong to your company");
        }
        Invoice updated = invoiceService.extendDueDate(invoiceId, additionalDays);
        return ResponseEntity.ok(toDto(updated));
    }

    @GetMapping("/summary")
    public ResponseEntity<PaymentSummaryDTO> getPaymentSummary() {
        Long companyId = getCurrentCompanyIdOrForbidden();
        InvoiceService.PaymentSummary summary = invoiceService.getPaymentSummary(companyId);
        return ResponseEntity.ok(new PaymentSummaryDTO(
                summary.getTotalInvoiced(),
                summary.getTotalPaid(),
                summary.getTotalOverdue(),
                summary.getTotalOutstanding()
        ));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<InvoiceDTO>> getOverdueInvoices() {
        Long companyId = getCurrentCompanyIdOrForbidden();
        List<Invoice> overdueInvoices = invoiceService.getOverdueInvoices(companyId);
        return ResponseEntity.ok(overdueInvoices.stream().map(this::toDto).collect(Collectors.toList()));
    }

    // DTO for payment summary
    public record PaymentSummaryDTO(
            BigDecimal totalInvoiced,
            BigDecimal totalPaid,
            BigDecimal totalOverdue,
            BigDecimal totalOutstanding
    ) {}
}



