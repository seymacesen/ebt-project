package com.ebt.ebt_backendd.application.service;

import com.ebt.ebt_backendd.domain.model.*;
import com.ebt.ebt_backendd.infrastructure.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    private static final DateTimeFormatter INVOICE_NUMBER_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final BigDecimal TAX_RATE = BigDecimal.valueOf(18.0); // %18 KDV

    /**
     * Generate invoice for approved capacity request by ID
     * Note: This method requires the CapacityRequest to be passed from the calling service
     */
    public Invoice generateInvoiceById(Long capacityRequestId) {
        log.info("Generating invoice for capacity request ID: {}", capacityRequestId);
        
        // This method is deprecated - use generateInvoice(CapacityRequest) instead
        throw new UnsupportedOperationException("Use generateInvoice(CapacityRequest) instead. This method requires the CapacityRequest to be passed from the calling service.");
    }

    /**
     * Generate invoice for approved capacity request
     */
    public Invoice generateInvoice(CapacityRequest capacityRequest) {
        log.info("Generating invoice for capacity request: {}", capacityRequest.getId());

        // Validate capacity request
        if (capacityRequest.getStatus() != CapacityRequestStatus.APPROVED) {
            throw new IllegalStateException("Cannot generate invoice for non-approved capacity request");
        }

        // Check if invoice already exists
        Optional<Invoice> existingInvoice = invoiceRepository.findByInvoiceNumber(
                generateInvoiceNumber(capacityRequest));
        
        if (existingInvoice.isPresent()) {
            log.warn("Invoice already exists for capacity request: {}", capacityRequest.getId());
            return existingInvoice.get();
        }

        // Create invoice
        Invoice invoice = createInvoiceFromCapacityRequest(capacityRequest);
        
        // Save invoice
        Invoice savedInvoice = invoiceRepository.save(invoice);
        
        // Automatically send the invoice (change status to SENT)
        savedInvoice.setStatus(InvoiceStatus.SENT);
        savedInvoice.setNotes(savedInvoice.getNotes() + " - Automatically sent on " + LocalDate.now());
        savedInvoice = invoiceRepository.save(savedInvoice);
        
        log.info("Invoice generated and sent successfully: {}", savedInvoice.getInvoiceNumber());
        
        return savedInvoice;
    }

    /**
     * Generate invoice number
     */
    private String generateInvoiceNumber(CapacityRequest capacityRequest) {
        String datePrefix = LocalDate.now().format(INVOICE_NUMBER_FORMAT);
        String companyPrefix = capacityRequest.getLocation().getCompany().getName()
                .substring(0, Math.min(3, capacityRequest.getLocation().getCompany().getName().length()))
                .toUpperCase();
        
        return String.format("INV-%s-%s-%d", datePrefix, companyPrefix, capacityRequest.getId());
    }

    /**
     * Create invoice from capacity request
     */
    private Invoice createInvoiceFromCapacityRequest(CapacityRequest capacityRequest) {
        Location location = capacityRequest.getLocation();
        Company company = location.getCompany();

        // Calculate amounts
        BigDecimal quantity = BigDecimal.valueOf(capacityRequest.getRequestedCapacity());
        BigDecimal unitPrice = capacityRequest.getUnitPrice() != null ? 
                capacityRequest.getUnitPrice() : BigDecimal.valueOf(50.00);
        
        BigDecimal subtotal = quantity.multiply(unitPrice);
        BigDecimal discountAmount = capacityRequest.getDiscountAmount() != null ? 
                capacityRequest.getDiscountAmount() : BigDecimal.ZERO;
        
        BigDecimal taxableAmount = subtotal.subtract(discountAmount);
        BigDecimal taxAmount = taxableAmount.multiply(TAX_RATE)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        
        BigDecimal totalAmount = taxableAmount.add(taxAmount);

        // Set due date (30 days from invoice date)
        LocalDate invoiceDate = LocalDate.now();
        LocalDate dueDate = invoiceDate.plusDays(30);

        return Invoice.builder()
                .invoiceNumber(generateInvoiceNumber(capacityRequest))
                .invoiceDate(invoiceDate)
                .dueDate(dueDate)
                .status(InvoiceStatus.DRAFT)
                .subtotal(subtotal)
                .taxAmount(taxAmount)
                .discountAmount(discountAmount)
                .totalAmount(totalAmount)
                .currency("TRY")
                .notes("Invoice generated for capacity request: " + capacityRequest.getId())
                .paymentTerms("Net 30")
                .company(company)
                .location(location)
                .build();
    }

    /**
     * Send invoice to customer
     */
    public Invoice sendInvoice(Long invoiceId) {
        Invoice invoice = getInvoiceById(invoiceId);
        
        if (invoice.getStatus() != InvoiceStatus.DRAFT) {
            throw new IllegalStateException("Only draft invoices can be sent");
        }

        invoice.setStatus(InvoiceStatus.SENT);
        invoice.setNotes(invoice.getNotes() + " - Invoice sent on " + LocalDate.now());
        
        Invoice savedInvoice = invoiceRepository.save(invoice);
        
        log.info("Invoice sent: {}", savedInvoice.getInvoiceNumber());
        
        return savedInvoice;
    }

    /**
     * Record payment for invoice
     */
    public Invoice recordPayment(Long invoiceId, BigDecimal amount, String paymentMethod) {
        Invoice invoice = getInvoiceById(invoiceId);
        
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new IllegalStateException("Invoice is already fully paid");
        }

        BigDecimal currentPaidAmount = invoice.getPaidAmount() != null ? 
                invoice.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal newPaidAmount = currentPaidAmount.add(amount);
        
        invoice.setPaidAmount(newPaidAmount);
        invoice.setPaymentMethod(paymentMethod);
        invoice.setPaidDate(LocalDate.now());

        // Update status based on payment amount
        if (newPaidAmount.compareTo(invoice.getTotalAmount()) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else if (newPaidAmount.compareTo(BigDecimal.ZERO) > 0) {
            invoice.setStatus(InvoiceStatus.PARTIAL_PAID);
        }

        Invoice savedInvoice = invoiceRepository.save(invoice);
        
        log.info("Payment recorded for invoice: {}, amount: {}", 
                savedInvoice.getInvoiceNumber(), amount);
        
        return savedInvoice;
    }

    /**
     * Get invoice by ID
     */
    public Invoice getInvoiceById(Long invoiceId) {
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + invoiceId));
    }

    /**
     * Get invoice by invoice number
     */
    public Invoice getInvoiceByNumber(String invoiceNumber) {
        return invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + invoiceNumber));
    }

    /**
     * Get all invoices for a company
     */
    public List<Invoice> getInvoicesByCompany(Long companyId) {
        return invoiceRepository.findByCompanyIdOrderByInvoiceDateDesc(companyId);
    }

    /**
     * Get invoices by company ID and date range
     */
    public List<Invoice> getInvoicesByCompanyAndDateRange(Long companyId, LocalDate startDate, LocalDate endDate) {
        log.info("Getting invoices for company ID: {} between {} and {}", companyId, startDate, endDate);
        return invoiceRepository.findByCompanyIdAndDateRange(companyId, startDate, endDate);
    }

    /**
     * Get invoices by status
     */
    public List<Invoice> getInvoicesByStatus(InvoiceStatus status) {
        return invoiceRepository.findByStatus(status);
    }

    /**
     * Get overdue invoices
     */
    public List<Invoice> getOverdueInvoices() {
        return invoiceRepository.findOverdueInvoices(InvoiceStatus.PAID, LocalDate.now());
    }

    /**
     * Update invoice status
     */
    public Invoice updateInvoiceStatus(Long invoiceId, InvoiceStatus newStatus) {
        Invoice invoice = getInvoiceById(invoiceId);
        
        // Validate status transition
        validateStatusTransition(invoice.getStatus(), newStatus);
        
        invoice.setStatus(newStatus);
        
        Invoice savedInvoice = invoiceRepository.save(invoice);
        
        log.info("Invoice status updated: {} -> {}", 
                invoice.getStatus(), newStatus);
        
        return savedInvoice;
    }

    /**
     * Validate status transition
     */
    private void validateStatusTransition(InvoiceStatus currentStatus, InvoiceStatus newStatus) {
        // Add business logic for valid status transitions
        if (currentStatus == InvoiceStatus.PAID && newStatus != InvoiceStatus.PAID) {
            throw new IllegalStateException("Cannot change status of paid invoice");
        }
        
        if (currentStatus == InvoiceStatus.CANCELLED && newStatus != InvoiceStatus.CANCELLED) {
            throw new IllegalStateException("Cannot change status of cancelled invoice");
        }
    }

    /**
     * Get invoice summary for company
     */
    public InvoiceSummary getInvoiceSummary(Long companyId) {
        Long totalInvoices = invoiceRepository.countByCompanyIdAndStatus(companyId, null);
        Long paidInvoices = invoiceRepository.countByCompanyIdAndStatus(companyId, InvoiceStatus.PAID);
        Long pendingInvoices = invoiceRepository.countByCompanyIdAndStatus(companyId, InvoiceStatus.SENT);
        Long overdueInvoices = invoiceRepository.countByCompanyIdAndStatus(companyId, InvoiceStatus.OVERDUE);
        
        Double totalAmount = invoiceRepository.sumTotalAmountByCompanyIdAndStatus(companyId, null);
        Double paidAmount = invoiceRepository.sumTotalAmountByCompanyIdAndStatus(companyId, InvoiceStatus.PAID);
        Double pendingAmount = invoiceRepository.sumTotalAmountByCompanyIdAndStatus(companyId, InvoiceStatus.SENT);
        
        return InvoiceSummary.builder()
                .totalInvoices(totalInvoices)
                .paidInvoices(paidInvoices)
                .pendingInvoices(pendingInvoices)
                .overdueInvoices(overdueInvoices)
                .totalAmount(BigDecimal.valueOf(totalAmount != null ? totalAmount : 0.0))
                .paidAmount(BigDecimal.valueOf(paidAmount != null ? paidAmount : 0.0))
                .pendingAmount(BigDecimal.valueOf(pendingAmount != null ? pendingAmount : 0.0))
                .build();
    }

    // Inner class for invoice summary
    public static class InvoiceSummary {
        private Long totalInvoices;
        private Long paidInvoices;
        private Long pendingInvoices;
        private Long overdueInvoices;
        private BigDecimal totalAmount;
        private BigDecimal paidAmount;
        private BigDecimal pendingAmount;

        // Builder pattern
        public static InvoiceSummaryBuilder builder() {
            return new InvoiceSummaryBuilder();
        }

        // Getters and setters
        public Long getTotalInvoices() { return totalInvoices; }
        public void setTotalInvoices(Long totalInvoices) { this.totalInvoices = totalInvoices; }
        public Long getPaidInvoices() { return paidInvoices; }
        public void setPaidInvoices(Long paidInvoices) { this.paidInvoices = paidInvoices; }
        public Long getPendingInvoices() { return pendingInvoices; }
        public void setPendingInvoices(Long pendingInvoices) { this.pendingInvoices = pendingInvoices; }
        public Long getOverdueInvoices() { return overdueInvoices; }
        public void setOverdueInvoices(Long overdueInvoices) { this.overdueInvoices = overdueInvoices; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
        public BigDecimal getPaidAmount() { return paidAmount; }
        public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
        public BigDecimal getPendingAmount() { return pendingAmount; }
        public void setPendingAmount(BigDecimal pendingAmount) { this.pendingAmount = pendingAmount; }

        public static class InvoiceSummaryBuilder {
            private InvoiceSummary summary = new InvoiceSummary();

            public InvoiceSummaryBuilder totalInvoices(Long totalInvoices) {
                summary.totalInvoices = totalInvoices;
                return this;
            }

            public InvoiceSummaryBuilder paidInvoices(Long paidInvoices) {
                summary.paidInvoices = paidInvoices;
                return this;
            }

            public InvoiceSummaryBuilder pendingInvoices(Long pendingInvoices) {
                summary.pendingInvoices = pendingInvoices;
                return this;
            }

            public InvoiceSummaryBuilder overdueInvoices(Long overdueInvoices) {
                summary.overdueInvoices = overdueInvoices;
                return this;
            }

            public InvoiceSummaryBuilder totalAmount(BigDecimal totalAmount) {
                summary.totalAmount = totalAmount;
                return this;
            }

            public InvoiceSummaryBuilder paidAmount(BigDecimal paidAmount) {
                summary.paidAmount = paidAmount;
                return this;
            }

            public InvoiceSummaryBuilder pendingAmount(BigDecimal pendingAmount) {
                summary.pendingAmount = pendingAmount;
                return this;
            }

            public InvoiceSummary build() {
                return summary;
            }
        }
    }

    /**
     * Create payment plan for invoice
     */
    public Invoice createPaymentPlan(Long invoiceId, int numberOfInstallments, int daysBetweenInstallments) {
        log.info("Creating payment plan for invoice ID: {}, installments: {}, days: {}", 
                invoiceId, numberOfInstallments, daysBetweenInstallments);
        
        Invoice invoice = getInvoiceById(invoiceId);
        
        // Validate invoice status
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new IllegalStateException("Cannot create payment plan for paid invoice");
        }
        
        // Calculate installment amount
        BigDecimal remainingAmount = invoice.getTotalAmount().subtract(
                invoice.getPaidAmount() != null ? invoice.getPaidAmount() : BigDecimal.ZERO);
        BigDecimal installmentAmount = remainingAmount.divide(
                BigDecimal.valueOf(numberOfInstallments), 2, RoundingMode.HALF_UP);
        
        // Set payment terms
        String paymentTerms = String.format("Taksitli ödeme: %d taksit, %d gün aralıkla, Taksit tutarı: %s TL", 
                numberOfInstallments, daysBetweenInstallments, installmentAmount);
        
        invoice.setPaymentTerms(paymentTerms);
        
        // Extend due date if needed
        LocalDate newDueDate = LocalDate.now().plusDays(
                (numberOfInstallments - 1) * daysBetweenInstallments);
        invoice.setDueDate(newDueDate);
        
        // Save invoice
        Invoice savedInvoice = invoiceRepository.save(invoice);
        
        log.info("Payment plan created successfully for invoice: {}", savedInvoice.getInvoiceNumber());
        
        return savedInvoice;
    }

    /**
     * Extend due date for invoice
     */
    public Invoice extendDueDate(Long invoiceId, int additionalDays) {
        log.info("Extending due date for invoice ID: {} by {} days", invoiceId, additionalDays);
        
        Invoice invoice = getInvoiceById(invoiceId);
        
        // Validate invoice status
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new IllegalStateException("Cannot extend due date for paid invoice");
        }
        
        // Extend due date
        LocalDate newDueDate = invoice.getDueDate().plusDays(additionalDays);
        invoice.setDueDate(newDueDate);
        
        // Update payment terms
        String currentTerms = invoice.getPaymentTerms() != null ? invoice.getPaymentTerms() : "";
        String extendedTerms = currentTerms + String.format(" (Vade %d gün uzatıldı)", additionalDays);
        invoice.setPaymentTerms(extendedTerms);
        
        // Save invoice
        Invoice savedInvoice = invoiceRepository.save(invoice);
        
        log.info("Due date extended successfully for invoice: {}", savedInvoice.getInvoiceNumber());
        
        return savedInvoice;
    }

    /**
     * Generate invoices for all approved capacity requests of a company
     * Note: This method requires the approved capacity requests to be passed from the calling service
     */
    public List<Invoice> generateInvoicesForCompany(List<CapacityRequest> approvedRequests) {
        log.info("Generating invoices for {} approved capacity requests", approvedRequests.size());
        
        List<Invoice> generatedInvoices = new ArrayList<>();
        
        for (CapacityRequest request : approvedRequests) {
            try {
                // Check if invoice already exists
                Optional<Invoice> existingInvoice = invoiceRepository.findByInvoiceNumber(
                        generateInvoiceNumber(request));
                
                if (existingInvoice.isEmpty()) {
                    Invoice invoice = generateInvoice(request);
                    generatedInvoices.add(invoice);
                    log.info("Generated and sent invoice {} for capacity request {}", 
                            invoice.getInvoiceNumber(), request.getId());
                }
            } catch (Exception e) {
                log.error("Failed to generate invoice for capacity request {}: {}", 
                        request.getId(), e.getMessage());
            }
        }
        
        return generatedInvoices;
    }

    /**
     * Get pending capacity requests (approved but no invoice) for a company
     * Note: This method requires the approved capacity requests to be passed from the calling service
     */
    public List<Object> getPendingCapacityRequests(List<CapacityRequest> approvedRequests) {
        log.info("Getting pending capacity requests for {} approved requests", approvedRequests.size());
        
        List<Object> pendingRequests = new ArrayList<>();
        
        for (CapacityRequest request : approvedRequests) {
            // Check if invoice already exists
            Optional<Invoice> existingInvoice = invoiceRepository.findByInvoiceNumber(
                    generateInvoiceNumber(request));
            
            if (existingInvoice.isEmpty()) {
                // Create a simple DTO with essential information
                Map<String, Object> requestInfo = new HashMap<>();
                requestInfo.put("id", request.getId());
                requestInfo.put("requestDate", request.getRequestDate());
                requestInfo.put("requestedCapacity", request.getRequestedCapacity());
                requestInfo.put("locationName", request.getLocation().getName());
                requestInfo.put("companyName", request.getLocation().getCompany().getName());
                requestInfo.put("unitPrice", request.getUnitPrice());
                requestInfo.put("totalPrice", request.getTotalPrice());
                requestInfo.put("finalPrice", request.getFinalPrice());
                
                pendingRequests.add(requestInfo);
            }
        }
        
        return pendingRequests;
    }

    /**
     * Get overdue invoices for company
     */
    public List<Invoice> getOverdueInvoices(Long companyId) {
        log.info("Getting overdue invoices for company ID: {}", companyId);
        
        LocalDate today = LocalDate.now();
        return invoiceRepository.findByCompanyIdAndStatusNotAndDueDateBefore(
                companyId, InvoiceStatus.PAID, today);
    }

    /**
     * Get payment summary for company
     */
    public PaymentSummary getPaymentSummary(Long companyId) {
        log.info("Getting payment summary for company ID: {}", companyId);
        
        List<Invoice> companyInvoices = invoiceRepository.findByCompanyId(companyId);
        
        BigDecimal totalInvoiced = companyInvoices.stream()
                .map(Invoice::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalPaid = companyInvoices.stream()
                .map(invoice -> invoice.getPaidAmount() != null ? invoice.getPaidAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalOverdue = companyInvoices.stream()
                .filter(invoice -> invoice.getDueDate().isBefore(LocalDate.now()) && 
                        invoice.getStatus() != InvoiceStatus.PAID)
                .map(Invoice::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return PaymentSummary.builder()
                .totalInvoiced(totalInvoiced)
                .totalPaid(totalPaid)
                .totalOverdue(totalOverdue)
                .totalOutstanding(totalInvoiced.subtract(totalPaid))
                .build();
    }

    // Inner class for payment summary
    public static class PaymentSummary {
        private BigDecimal totalInvoiced;
        private BigDecimal totalPaid;
        private BigDecimal totalOverdue;
        private BigDecimal totalOutstanding;

        // Builder pattern
        public static PaymentSummaryBuilder builder() {
            return new PaymentSummaryBuilder();
        }

        // Getters and setters
        public BigDecimal getTotalInvoiced() { return totalInvoiced; }
        public void setTotalInvoiced(BigDecimal totalInvoiced) { this.totalInvoiced = totalInvoiced; }
        public BigDecimal getTotalPaid() { return totalPaid; }
        public void setTotalPaid(BigDecimal totalPaid) { this.totalPaid = totalPaid; }
        public BigDecimal getTotalOverdue() { return totalOverdue; }
        public void setTotalOverdue(BigDecimal totalOverdue) { this.totalOverdue = totalOverdue; }
        public BigDecimal getTotalOutstanding() { return totalOutstanding; }
        public void setTotalOutstanding(BigDecimal totalOutstanding) { this.totalOutstanding = totalOutstanding; }

        public static class PaymentSummaryBuilder {
            private PaymentSummary summary = new PaymentSummary();

            public PaymentSummaryBuilder totalInvoiced(BigDecimal totalInvoiced) {
                summary.totalInvoiced = totalInvoiced;
                return this;
            }

            public PaymentSummaryBuilder totalPaid(BigDecimal totalPaid) {
                summary.totalPaid = totalPaid;
                return this;
            }

            public PaymentSummaryBuilder totalOverdue(BigDecimal totalOverdue) {
                summary.totalOverdue = totalOverdue;
                return this;
            }

            public PaymentSummaryBuilder totalOutstanding(BigDecimal totalOutstanding) {
                summary.totalOutstanding = totalOutstanding;
                return this;
            }

            public PaymentSummary build() {
                return summary;
            }
        }
    }
}
