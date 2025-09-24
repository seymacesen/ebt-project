package com.ebt.ebt_backendd.infrastructure.service;

import com.ebt.ebt_backendd.domain.model.Invoice;
import com.ebt.ebt_backendd.domain.model.AllocationSummary;
import com.ebt.ebt_backendd.domain.model.Company;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
//import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
//import com.itextpdf.kernel.colors.ColorConstants;
//import com.itextpdf.layout.borders.SolidBorder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
@Slf4j
public class PDFReportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy", new Locale("tr", "TR"));
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("tr", "TR"));

    /**
     * Fatura İcmal Raporu PDF'i oluşturur
     */
    public byte[] generateInvoiceSummaryReport(Company company, List<Invoice> invoices, 
                                            List<AllocationSummary> allocationSummaries, 
                                            LocalDate startDate, LocalDate endDate) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Font'ları yükle
            PdfFont titleFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont headerFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            PdfFont normalFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);

            // Başlık
            Paragraph title = new Paragraph("FATURA İCMAL RAPORU")
                    .setFont(titleFont)
                    .setFontSize(20)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);

            // Alt başlık - Dönem bilgisi
            Paragraph subtitle = new Paragraph(startDate.format(MONTH_FORMATTER) + " - " + endDate.format(MONTH_FORMATTER))
                    .setFont(normalFont)
                    .setFontSize(14)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(subtitle);

            // Şirket Bilgileri
            addCompanyInfo(document, company, headerFont, normalFont);

            // Rapor Tarihi
            addReportDate(document, startDate, endDate, headerFont, normalFont);

            // Özet Tablo
            addSummaryTable(document, allocationSummaries, headerFont, normalFont);

            // Fatura Detayları
            addInvoiceDetails(document, invoices, headerFont, normalFont);

            // Toplam Bilgileri
            addTotalSummary(document, invoices, allocationSummaries, headerFont, normalFont);

            document.close();
            return baos.toByteArray();

        } catch (IOException e) {
            log.error("PDF oluşturulurken hata: {}", e.getMessage(), e);
            throw new RuntimeException("PDF oluşturulamadı", e);
        }
    }

    private void addCompanyInfo(Document document, Company company, PdfFont headerFont, PdfFont normalFont) {
        Table companyTable = new Table(2).useAllAvailableWidth();
        
        companyTable.addCell(new Cell().add(new Paragraph("Şirket Adı:").setFont(headerFont)).setBorder(null));
        companyTable.addCell(new Cell().add(new Paragraph(company.getName()).setFont(normalFont)).setBorder(null));
        
        companyTable.addCell(new Cell().add(new Paragraph("Adres:").setFont(headerFont)).setBorder(null));
        companyTable.addCell(new Cell().add(new Paragraph(company.getAddress() != null ? company.getAddress() : "-").setFont(normalFont)).setBorder(null));
        
        companyTable.addCell(new Cell().add(new Paragraph("Telefon:").setFont(headerFont)).setBorder(null));
        companyTable.addCell(new Cell().add(new Paragraph(company.getPhone() != null ? company.getPhone() : "-").setFont(normalFont)).setBorder(null));

        document.add(companyTable);
        document.add(new Paragraph("").setMarginBottom(20));
    }

    private void addReportDate(Document document, LocalDate startDate, LocalDate endDate, PdfFont headerFont, PdfFont normalFont) {
        Table dateTable = new Table(2).useAllAvailableWidth();
        
        dateTable.addCell(new Cell().add(new Paragraph("Rapor Dönemi:").setFont(headerFont)).setBorder(null));
        dateTable.addCell(new Cell().add(new Paragraph(
            startDate.format(DATE_FORMATTER) + " - " + endDate.format(DATE_FORMATTER)
        ).setFont(normalFont)).setBorder(null));
        
        dateTable.addCell(new Cell().add(new Paragraph("Rapor Tarihi:").setFont(headerFont)).setBorder(null));
        dateTable.addCell(new Cell().add(new Paragraph(
            LocalDate.now().format(DATE_FORMATTER)
        ).setFont(normalFont)).setBorder(null));

        document.add(dateTable);
        document.add(new Paragraph("").setMarginBottom(20));
    }

    private void addSummaryTable(Document document, List<AllocationSummary> summaries, PdfFont headerFont, PdfFont normalFont) {
        Paragraph summaryTitle = new Paragraph("TAHSİSAT ÖZETİ")
                .setFont(headerFont)
                .setFontSize(16)
                .setMarginBottom(10);
        document.add(summaryTitle);

        Table summaryTable = new Table(6).useAllAvailableWidth();
        
        // Header
        summaryTable.addHeaderCell(new Cell().add(new Paragraph("Tarih").setFont(headerFont)).setTextAlignment(TextAlignment.CENTER));
        summaryTable.addHeaderCell(new Cell().add(new Paragraph("Toplam İstek").setFont(headerFont)).setTextAlignment(TextAlignment.CENTER));
        summaryTable.addHeaderCell(new Cell().add(new Paragraph("Onaylanan").setFont(headerFont)).setTextAlignment(TextAlignment.CENTER));
        summaryTable.addHeaderCell(new Cell().add(new Paragraph("Reddedilen").setFont(headerFont)).setTextAlignment(TextAlignment.CENTER));
        summaryTable.addHeaderCell(new Cell().add(new Paragraph("Toplam Kapasite").setFont(headerFont)).setTextAlignment(TextAlignment.CENTER));
        summaryTable.addHeaderCell(new Cell().add(new Paragraph("Toplam Tutar").setFont(headerFont)).setTextAlignment(TextAlignment.CENTER));

        // Data
        for (AllocationSummary summary : summaries) {
            summaryTable.addCell(new Cell().add(new Paragraph(
                summary.getSummaryDate().format(DATE_FORMATTER)
            ).setFont(normalFont)).setTextAlignment(TextAlignment.CENTER));
            
            summaryTable.addCell(new Cell().add(new Paragraph(
                String.valueOf(summary.getTotalRequests())
            ).setFont(normalFont)).setTextAlignment(TextAlignment.CENTER));
            
            summaryTable.addCell(new Cell().add(new Paragraph(
                String.valueOf(summary.getApprovedRequests())
            ).setFont(normalFont)).setTextAlignment(TextAlignment.CENTER));
            
            summaryTable.addCell(new Cell().add(new Paragraph(
                String.valueOf(summary.getRejectedRequests())
            ).setFont(normalFont)).setTextAlignment(TextAlignment.CENTER));
            
            summaryTable.addCell(new Cell().add(new Paragraph(
                summary.getTotalAllocatedCapacity() + " m³"
            ).setFont(normalFont)).setTextAlignment(TextAlignment.CENTER));
            
            summaryTable.addCell(new Cell().add(new Paragraph(
                String.format("%,.2f TL", summary.getFinalAmount())
            ).setFont(normalFont)).setTextAlignment(TextAlignment.CENTER));
        }

        document.add(summaryTable);
        document.add(new Paragraph("").setMarginBottom(20));
    }

    private void addInvoiceDetails(Document document, List<Invoice> invoices, PdfFont headerFont, PdfFont normalFont) {
        Paragraph invoiceTitle = new Paragraph("FATURA DETAYLARI")
                .setFont(headerFont)
                .setFontSize(16)
                .setMarginBottom(10);
        document.add(invoiceTitle);

        if (invoices.isEmpty()) {
            document.add(new Paragraph("Bu dönemde fatura bulunmamaktadır.").setFont(normalFont));
            document.add(new Paragraph("").setMarginBottom(20));
            return;
        }

        Table invoiceTable = new Table(6).useAllAvailableWidth();
        
        // Header
        invoiceTable.addHeaderCell(new Cell().add(new Paragraph("Fatura No").setFont(headerFont)).setTextAlignment(TextAlignment.CENTER));
        invoiceTable.addHeaderCell(new Cell().add(new Paragraph("Tarih").setFont(headerFont)).setTextAlignment(TextAlignment.CENTER));
        invoiceTable.addHeaderCell(new Cell().add(new Paragraph("Vade").setFont(headerFont)).setTextAlignment(TextAlignment.CENTER));
        invoiceTable.addHeaderCell(new Cell().add(new Paragraph("Tutar").setFont(headerFont)).setTextAlignment(TextAlignment.CENTER));
        invoiceTable.addHeaderCell(new Cell().add(new Paragraph("Durum").setFont(headerFont)).setTextAlignment(TextAlignment.CENTER));
        invoiceTable.addHeaderCell(new Cell().add(new Paragraph("Ödenen").setFont(headerFont)).setTextAlignment(TextAlignment.CENTER));

        // Data
        for (Invoice invoice : invoices) {
            invoiceTable.addCell(new Cell().add(new Paragraph(
                invoice.getInvoiceNumber()
            ).setFont(normalFont)).setTextAlignment(TextAlignment.CENTER));
            
            invoiceTable.addCell(new Cell().add(new Paragraph(
                invoice.getInvoiceDate().format(DATE_FORMATTER)
            ).setFont(normalFont)).setTextAlignment(TextAlignment.CENTER));
            
            invoiceTable.addCell(new Cell().add(new Paragraph(
                invoice.getDueDate().format(DATE_FORMATTER)
            ).setFont(normalFont)).setTextAlignment(TextAlignment.CENTER));
            
            invoiceTable.addCell(new Cell().add(new Paragraph(
                String.format("%,.2f TL", invoice.getTotalAmount())
            ).setFont(normalFont)).setTextAlignment(TextAlignment.CENTER));
            
            invoiceTable.addCell(new Cell().add(new Paragraph(
                getStatusText(invoice.getStatus().toString())
            ).setFont(normalFont)).setTextAlignment(TextAlignment.CENTER));
            
            invoiceTable.addCell(new Cell().add(new Paragraph(
                String.format("%,.2f TL", invoice.getPaidAmount() != null ? invoice.getPaidAmount() : 0.0)
            ).setFont(normalFont)).setTextAlignment(TextAlignment.CENTER));
        }

        document.add(invoiceTable);
        document.add(new Paragraph("").setMarginBottom(20));
    }

    private void addTotalSummary(Document document, List<Invoice> invoices, List<AllocationSummary> summaries, 
                               PdfFont headerFont, PdfFont normalFont) {
        // Toplam hesaplamaları
        double totalInvoiceAmount = invoices.stream()
                .mapToDouble(inv -> inv.getTotalAmount().doubleValue())
                .sum();
        
        double totalPaidAmount = invoices.stream()
                .mapToDouble(inv -> inv.getPaidAmount() != null ? inv.getPaidAmount().doubleValue() : 0.0)
                .sum();
        
        double totalAllocationAmount = summaries.stream()
                .mapToDouble(summary -> summary.getFinalAmount().doubleValue())
                .sum();

        Table totalTable = new Table(2).useAllAvailableWidth();
        
        totalTable.addCell(new Cell().add(new Paragraph("TOPLAM FATURA TUTARI:").setFont(headerFont)).setBorder(null));
        totalTable.addCell(new Cell().add(new Paragraph(
            String.format("%,.2f TL", totalInvoiceAmount)
        ).setFont(headerFont)).setTextAlignment(TextAlignment.RIGHT).setBorder(null));
        
        totalTable.addCell(new Cell().add(new Paragraph("TOPLAM ÖDENEN TUTAR:").setFont(headerFont)).setBorder(null));
        totalTable.addCell(new Cell().add(new Paragraph(
            String.format("%,.2f TL", totalPaidAmount)
        ).setFont(headerFont)).setTextAlignment(TextAlignment.RIGHT).setBorder(null));
        
        totalTable.addCell(new Cell().add(new Paragraph("TOPLAM TAHKİKAT TUTARI:").setFont(headerFont)).setBorder(null));
        totalTable.addCell(new Cell().add(new Paragraph(
            String.format("%,.2f TL", totalAllocationAmount)
        ).setFont(headerFont)).setTextAlignment(TextAlignment.RIGHT).setBorder(null));
        
        totalTable.addCell(new Cell().add(new Paragraph("KALAN BORÇ:").setFont(headerFont)).setBorder(null));
        totalTable.addCell(new Cell().add(new Paragraph(
            String.format("%,.2f TL", totalInvoiceAmount - totalPaidAmount)
        ).setFont(headerFont)).setTextAlignment(TextAlignment.RIGHT).setBorder(null));

        document.add(totalTable);
    }

    private String getStatusText(String status) {
        switch (status) {
            case "PAID": return "Ödendi";
            case "PARTIALLY_PAID": return "Kısmi Ödeme";
            case "SENT": return "Gönderildi";
            case "DRAFT": return "Taslak";
            case "OVERDUE": return "Vadesi Geçti";
            case "DISPUTED": return "İtiraz";
            default: return status;
        }
    }
}
