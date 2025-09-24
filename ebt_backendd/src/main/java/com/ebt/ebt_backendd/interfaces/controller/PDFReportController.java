package com.ebt.ebt_backendd.interfaces.controller;

import com.ebt.ebt_backendd.domain.model.Company;
import com.ebt.ebt_backendd.domain.model.Invoice;
import com.ebt.ebt_backendd.domain.model.AllocationSummary;
import com.ebt.ebt_backendd.infrastructure.service.PDFReportService;
import com.ebt.ebt_backendd.application.service.CompanyService;
import com.ebt.ebt_backendd.application.service.InvoiceService;
import com.ebt.ebt_backendd.application.service.AllocationSummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pdf-reports")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "PDF Reports", description = "PDF rapor indirme işlemleri")
public class PDFReportController {

    private final PDFReportService pdfReportService;
    private final CompanyService companyService;
    private final InvoiceService invoiceService;
    private final AllocationSummaryService allocationSummaryService;

    @GetMapping("/invoice-summary/{companyId}")
    @PreAuthorize("hasAnyRole('CARRIER', 'SHIPPER')")
    @Operation(summary = "Fatura İcmal Raporu PDF İndir", 
               description = "Belirtilen şirket için fatura icmal raporunu PDF olarak indirir")
    public ResponseEntity<byte[]> downloadInvoiceSummaryReport(
            @PathVariable Long companyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        try {
            log.info("Fatura icmal raporu PDF'i oluşturuluyor. CompanyId: {}, StartDate: {}, EndDate: {}", 
                    companyId, startDate, endDate);

            // Şirket bilgilerini al
            Company company = companyService.getCompanyById(companyId);
            if (company == null) {
                return ResponseEntity.notFound().build();
            }

            // Faturaları al
            List<Invoice> invoices = invoiceService.getInvoicesByCompanyAndDateRange(companyId, startDate, endDate);
            
            // Tahsisat özetlerini al
            List<AllocationSummary> allocationSummaries = allocationSummaryService
                    .getAllocationSummariesByCompanyAndDateRange(companyId, startDate, endDate);

            // PDF oluştur
            byte[] pdfContent = pdfReportService.generateInvoiceSummaryReport(
                    company, invoices, allocationSummaries, startDate, endDate);

            // Dosya adını oluştur
            String fileName = String.format("fatura_icmal_%s_%s_%s.pdf", 
                    company.getName().replaceAll("\\s+", "_"),
                    startDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")),
                    endDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")));

            log.info("PDF raporu başarıyla oluşturuldu. Boyut: {} bytes", pdfContent.length);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfContent);

        } catch (Exception e) {
            log.error("PDF raporu oluşturulurken hata: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/invoice-summary/current-month/{companyId}")
    @PreAuthorize("hasAnyRole('CARRIER', 'SHIPPER')")
    @Operation(summary = "Bu Ay Fatura İcmal Raporu PDF İndir", 
               description = "Belirtilen şirket için bu ayın fatura icmal raporunu PDF olarak indirir")
    public ResponseEntity<byte[]> downloadCurrentMonthInvoiceSummaryReport(@PathVariable Long companyId) {
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());
        
        return downloadInvoiceSummaryReport(companyId, startDate, endDate);
    }

    @GetMapping("/invoice-summary/last-month/{companyId}")
    @PreAuthorize("hasAnyRole('CARRIER', 'SHIPPER')")
    @Operation(summary = "Geçen Ay Fatura İcmal Raporu PDF İndir", 
               description = "Belirtilen şirket için geçen ayın fatura icmal raporunu PDF olarak indirir")
    public ResponseEntity<byte[]> downloadLastMonthInvoiceSummaryReport(@PathVariable Long companyId) {
        LocalDate now = LocalDate.now();
        LocalDate lastMonth = now.minusMonths(1);
        LocalDate startDate = lastMonth.withDayOfMonth(1);
        LocalDate endDate = lastMonth.withDayOfMonth(lastMonth.lengthOfMonth());
        
        return downloadInvoiceSummaryReport(companyId, startDate, endDate);
    }
}

