package com.ebt.ebt_backendd.interfaces.controller;

import com.ebt.ebt_backendd.application.service.InvoiceService;
import com.ebt.ebt_backendd.application.service.CapacityRequestService;
import com.ebt.ebt_backendd.domain.model.Invoice;
import com.ebt.ebt_backendd.domain.model.InvoiceItem;
import com.ebt.ebt_backendd.domain.model.InvoiceStatus;
import com.ebt.ebt_backendd.domain.model.CapacityRequestStatus;
import com.ebt.ebt_backendd.domain.model.CapacityRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/invoices")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Invoice Management", description = "Invoice generation and management operations")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final CapacityRequestService capacityRequestService;

    // Lightweight DTO to avoid lazy proxy serialization issues
    public record InvoiceDTO(Long id, String invoiceNumber, String status, String currency,
                             String invoiceDate, String dueDate,
                             BigDecimal subtotal, BigDecimal taxAmount, BigDecimal discountAmount,
                             BigDecimal totalAmount, BigDecimal paidAmount,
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

    @PostMapping("/generate/{capacityRequestId}")
    @Operation(summary = "Generate invoice", description = "Generate a new invoice for a specific capacity request")
    public ResponseEntity<InvoiceDTO> generateInvoice(@PathVariable Long capacityRequestId) {
        log.info("Generating invoice for capacity request: {}", capacityRequestId);
        Invoice generatedInvoice = invoiceService.generateInvoiceById(capacityRequestId);
        return ResponseEntity.ok(toDto(generatedInvoice));
    }

    @PostMapping("/generate-for-company/{companyId}")
    @Operation(summary = "Generate invoices for company", description = "Generate invoices for all approved capacity requests of a company")
    public ResponseEntity<List<InvoiceDTO>> generateInvoicesForCompany(@PathVariable Long companyId) {
        log.info("Generating invoices for company: {}", companyId);
        
        // Get all approved capacity requests for the company
        List<CapacityRequest> approvedRequests = capacityRequestService.findByCompanyIdAndStatus(companyId, CapacityRequestStatus.APPROVED);
        
        // Generate invoices for all approved requests
        List<Invoice> generatedInvoices = invoiceService.generateInvoicesForCompany(approvedRequests);
        return ResponseEntity.ok(generatedInvoices.stream().map(this::toDto).collect(Collectors.toList()));
    }

    @GetMapping("/pending-capacity-requests/{companyId}")
    @Operation(summary = "Get pending capacity requests", description = "Get all approved capacity requests without invoices for a company")
    public ResponseEntity<List<Object>> getPendingCapacityRequests(@PathVariable Long companyId) {
        log.info("Getting pending capacity requests for company: {}", companyId);
        
        // Get all approved capacity requests for the company
        List<CapacityRequest> approvedRequests = capacityRequestService.findByCompanyIdAndStatus(companyId, CapacityRequestStatus.APPROVED);
        
        // Get pending requests (approved but no invoice)
        List<Object> pendingRequests = invoiceService.getPendingCapacityRequests(approvedRequests);
        return ResponseEntity.ok(pendingRequests);
    }

    @PostMapping("/{invoiceId}/send")
    @Operation(summary = "Send invoice", description = "Mark invoice as sent")
    public ResponseEntity<InvoiceDTO> sendInvoice(@PathVariable Long invoiceId) {
        log.info("Sending invoice: {}", invoiceId);
        Invoice sentInvoice = invoiceService.sendInvoice(invoiceId);
        return ResponseEntity.ok(toDto(sentInvoice));
    }

    // Payment recording moved to SHIPPER endpoint: /api/v1/my/invoices/{invoiceId}/payment

    @GetMapping("/{invoiceId}")
    @Operation(summary = "Get invoice by ID", description = "Retrieve a specific invoice")
    public ResponseEntity<InvoiceDTO> getInvoiceById(@PathVariable Long invoiceId) {
        log.info("Retrieving invoice: {}", invoiceId);
        Invoice invoice = invoiceService.getInvoiceById(invoiceId);
        return ResponseEntity.ok(toDto(invoice));
    }

    @GetMapping("/number/{invoiceNumber}")
    @Operation(summary = "Get invoice by number", description = "Retrieve invoice by invoice number")
    public ResponseEntity<InvoiceDTO> getInvoiceByNumber(@PathVariable String invoiceNumber) {
        log.info("Retrieving invoice by number: {}", invoiceNumber);
        Invoice invoice = invoiceService.getInvoiceByNumber(invoiceNumber);
        return ResponseEntity.ok(toDto(invoice));
    }

    @GetMapping("/company/{companyId}")
    @Operation(summary = "Get invoices by company", description = "Retrieve all invoices for a specific company")
    // @PreAuthorize("hasRole('CARRIER') or (hasRole('SHIPPER') and #companyId == principal.company?.id)")
    public ResponseEntity<List<InvoiceDTO>> getInvoicesByCompany(@PathVariable Long companyId) {
        log.info("=== INVOICE ENDPOINT CALLED === companyId: {}", companyId);
        
        // Yetki kontrolü
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object principal = auth != null ? auth.getPrincipal() : null;
        
        log.info("=== AUTH DEBUG === Principal: {}", principal);
        log.info("=== AUTH DEBUG === Principal class: {}", principal != null ? principal.getClass().getName() : "NULL");
        log.info("=== AUTH DEBUG === Is authenticated: {}", auth != null ? auth.isAuthenticated() : "NULL");
        log.info("=== AUTH DEBUG === Authorities: {}", auth != null ? auth.getAuthorities() : "NULL");
        
        if (principal instanceof com.ebt.ebt_backendd.domain.model.User user) {
            log.info("=== USER DEBUG === User ID: {}, Company: {}, Company ID: {}", 
                user.getId(), user.getCompany(), user.getCompany() != null ? user.getCompany().getId() : "NULL");
            log.info("=== USER DEBUG === User roles: {}", user.getRoles());
            log.info("=== USER DEBUG === User authorities: {}", user.getAuthorities());
            
            if (user.hasRole("CARRIER")) {
                // Admin tüm şirketlerin faturalarını görebilir
                log.info("Admin user accessing invoices for company: {}", companyId);
            } else if (user.hasRole("SHIPPER")) {
                // Shipper sadece kendi şirketinin faturalarını görebilir
                if (user.getCompany() == null || !companyId.equals(user.getCompany().getId())) {
                    log.warn("Shipper user {} trying to access invoices for company: {}", user.getId(), companyId);
                    log.warn("User company: {}, Requested company: {}", user.getCompany(), companyId);
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
                }
                log.info("Shipper user {} accessing own company invoices: {}", user.getId(), companyId);
            } else {
                log.warn("User {} has no recognized role. Roles: {}", user.getId(), user.getRoles());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        } else {
            log.warn("Principal is not a User instance: {}", principal);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        List<Invoice> invoices = invoiceService.getInvoicesByCompany(companyId);
        return ResponseEntity.ok(invoices.stream().map(this::toDto).collect(Collectors.toList()));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get invoices by status", description = "Retrieve invoices by status")
    public ResponseEntity<List<InvoiceDTO>> getInvoicesByStatus(@PathVariable InvoiceStatus status) {
        log.info("Retrieving invoices with status: {}", status);
        List<Invoice> invoices = invoiceService.getInvoicesByStatus(status);
        return ResponseEntity.ok(invoices.stream().map(this::toDto).collect(Collectors.toList()));
    }

    @GetMapping("/overdue")
    @Operation(summary = "Get overdue invoices", description = "Retrieve all overdue invoices")
    public ResponseEntity<List<InvoiceDTO>> getOverdueInvoices() {
        log.info("Retrieving overdue invoices");
        List<Invoice> overdueInvoices = invoiceService.getOverdueInvoices();
        return ResponseEntity.ok(overdueInvoices.stream().map(this::toDto).collect(Collectors.toList()));
    }

    // Arbitrary status update disabled; use send/payment flows

    @GetMapping("/summary")
    @Operation(summary = "Get invoice summary", description = "Get summary statistics for invoices")
    public ResponseEntity<InvoiceService.InvoiceSummary> getInvoiceSummary(
            @RequestParam(required = false) Long companyId) {
        
        log.info("Retrieving invoice summary for company: {}", companyId);
        
        try {
            InvoiceService.InvoiceSummary summary = invoiceService.getInvoiceSummary(companyId);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            log.error("Error retrieving invoice summary: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/items/{invoiceId}")
    @Operation(summary = "Get invoice items", description = "Retrieve all items for a specific invoice")
    public ResponseEntity<List<InvoiceItem>> getInvoiceItems(@PathVariable Long invoiceId) {
        log.info("Retrieving items for invoice: {}", invoiceId);
        
        try {
            List<InvoiceItem> items = invoiceService.getInvoiceById(invoiceId).getInvoiceItems();
            return ResponseEntity.ok(items);
        } catch (Exception e) {
            log.error("Error retrieving invoice items: {}", e.getMessage(), e);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check invoice service health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Invoice service is running");
    }

    @GetMapping("/test-auth")
    @Operation(summary = "Test authentication", description = "Test endpoint to check authentication and user info")
    public ResponseEntity<Object> testAuth() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object principal = auth != null ? auth.getPrincipal() : null;
        
        if (principal instanceof com.ebt.ebt_backendd.domain.model.User user) {
            return ResponseEntity.ok(Map.of(
                "authenticated", true,
                "userId", user.getId(),
                "username", user.getUsername(),
                "companyId", user.getCompany() != null ? user.getCompany().getId() : null,
                "companyName", user.getCompany() != null ? user.getCompany().getName() : null,
                "roles", user.getRoles().stream().map(role -> role.getName()).collect(Collectors.toList()),
                "authorities", user.getAuthorities().stream().map(authority -> authority.getAuthority()).collect(Collectors.toList())
            ));
        } else {
            return ResponseEntity.ok(Map.of(
                "authenticated", auth != null ? auth.isAuthenticated() : false,
                "principal", principal != null ? principal.getClass().getName() : "null",
                "authorities", auth != null ? auth.getAuthorities().stream().map(authority -> authority.getAuthority()).collect(Collectors.toList()) : new ArrayList<>()
            ));
        }
    }
}
