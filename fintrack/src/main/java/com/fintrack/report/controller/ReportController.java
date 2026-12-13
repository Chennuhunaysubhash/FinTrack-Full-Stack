package com.fintrack.report.controller;

import com.fintrack.report.dto.ReportData;
import com.fintrack.report.dto.ReportRequest;
import com.fintrack.report.dto.ReportResponse;
import com.fintrack.report.service.ReportService;
import com.fintrack.common.dto.ApiResponse;
import com.fintrack.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Tag(name = "Reports", description = "PDF and CSV report generation")
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    // In-memory store for generated report PDFs keyed by reportId
    private final Map<String, byte[]> generatedReports = new ConcurrentHashMap<>();

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(
            summary = "Download PDF report",
            description = "Generates and downloads a PDF financial report for a date range",
            tags = {"Reports"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "PDF report generated successfully",
                content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE)),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token")
    })
    @GetMapping(value = "/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> getPdfReport(@AuthenticationPrincipal SecurityUser securityUser,
                                                @Parameter(description = "Start date (YYYY-MM-DD)", example = "2026-12-01")
                                                 @RequestParam(required = false) String startDate,
                                                @Parameter(description = "End date (YYYY-MM-DD)", example = "2026-12-31")
                                                 @RequestParam(required = false) String endDate,
                                                HttpServletResponse response) throws Exception {
        ReportRequest request = new ReportRequest(
                startDate != null ? LocalDate.parse(startDate) : null,
                endDate != null ? LocalDate.parse(endDate) : null,
                "PDF"
        );
        ReportData reportData = reportService.generateReportData(securityUser.getId(), request, "Custom Report");
        byte[] pdfBytes = reportService.generatePdfReport(reportData);

        String filename = "fintrack-report-" + UUID.randomUUID() + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(pdfBytes);
    }

    @Operation(
            summary = "Download CSV report",
            description = "Generates and downloads a CSV financial report for a date range",
            tags = {"Reports"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "CSV report generated successfully",
                content = @Content(mediaType = "text/csv")),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token")
    })
    @GetMapping(value = "/csv", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<byte[]> getCsvReport(@AuthenticationPrincipal SecurityUser securityUser,
                                                @Parameter(description = "Start date (YYYY-MM-DD)", example = "2026-12-01")
                                                 @RequestParam(required = false) String startDate,
                                                @Parameter(description = "End date (YYYY-MM-DD)", example = "2026-12-31")
                                                 @RequestParam(required = false) String endDate) throws Exception {
        ReportRequest request = new ReportRequest(
                startDate != null ? LocalDate.parse(startDate) : null,
                endDate != null ? LocalDate.parse(endDate) : null,
                "CSV"
        );
        ReportData reportData = reportService.generateReportData(securityUser.getId(), request, "Custom Report");
        String csvContent = reportService.generateCsvReport(reportData);
        byte[] csvBytes = csvContent.getBytes(java.nio.charset.StandardCharsets.UTF_8);

        String filename = "fintrack-report-" + UUID.randomUUID() + ".csv";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(csvBytes);
    }

    @Operation(
            summary = "Generate monthly report",
            description = "Generates a monthly report for a specific year-month",
            tags = {"Reports"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/monthly")
    public ResponseEntity<ApiResponse> getMonthlyReport(@AuthenticationPrincipal SecurityUser securityUser,
                                                         @Parameter(description = "Year-month (YYYY-MM)", example = "2026-12")
                                                            @RequestParam(required = false) String yearMonth) {
        LocalDate period;
        if (yearMonth != null) {
            period = YearMonth.parse(yearMonth).atDay(1);
        } else {
            period = YearMonth.now().atDay(1);
        }
        LocalDate startDate = period;
        LocalDate endDate = period.plusMonths(1).minusDays(1);

        ReportRequest request = new ReportRequest(startDate, endDate, "MONTHLY");
        ReportData reportData = reportService.generateReportData(securityUser.getId(), request, "Monthly Report");
        byte[] pdfBytes;
        try {
            pdfBytes = reportService.generatePdfReport(reportData);
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to generate monthly report: " + e.getMessage()));
        }
        String reportId = UUID.randomUUID().toString();
        generatedReports.put(reportId, pdfBytes);
        return ResponseEntity.ok(ApiResponse.success("Monthly report generated",
                new ReportResponse(reportId, "MONTHLY", reportData.generatedAt(),
                        reportData.startDate(), reportData.endDate(),
                        "/api/reports/download/" + reportId)));
    }

    @Operation(
            summary = "Generate yearly report",
            description = "Generates a yearly report for a specific year",
            tags = {"Reports"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/yearly")
    public ResponseEntity<ApiResponse> getYearlyReport(@AuthenticationPrincipal SecurityUser securityUser,
                                                        @Parameter(description = "Year (YYYY)", example = "2026")
                                                            @RequestParam(required = false) String year) {
        LocalDate startDate;
        LocalDate endDate;
        if (year != null) {
            startDate = LocalDate.parse(year + "-01-01");
            endDate = LocalDate.parse(year + "-12-31");
        } else {
            int currentYear = LocalDate.now().getYear();
            startDate = LocalDate.of(currentYear, 1, 1);
            endDate = LocalDate.of(currentYear, 12, 31);
        }

        ReportRequest request = new ReportRequest(startDate, endDate, "YEARLY");
        ReportData reportData = reportService.generateReportData(securityUser.getId(), request, "Yearly Report");
        byte[] pdfBytes;
        try {
            pdfBytes = reportService.generatePdfReport(reportData);
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to generate yearly report: " + e.getMessage()));
        }
        String reportId = UUID.randomUUID().toString();
        generatedReports.put(reportId, pdfBytes);
        return ResponseEntity.ok(ApiResponse.success("Yearly report generated",
                new ReportResponse(reportId, "YEARLY", reportData.generatedAt(),
                        reportData.startDate(), reportData.endDate(),
                        "/api/reports/download/" + reportId)));
    }

    @Operation(
            summary = "List available report formats",
            description = "Retrieves a list of available report formats",
            tags = {"Reports"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping
    public ResponseEntity<ApiResponse> listReportFormats() {
        List<String> formats = List.of("PDF", "CSV", "MONTHLY", "YEARLY");
        return ResponseEntity.ok(ApiResponse.success("Available report formats", formats));
    }

    @Operation(
            summary = "Download generated report by ID",
            description = "Downloads a previously generated monthly/yearly PDF report by its report ID",
            tags = {"Reports"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Report downloaded successfully",
                content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE)),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Report not found")
    })
    @GetMapping(value = "/download/{reportId}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadReport(@PathVariable String reportId) {
        byte[] pdfBytes = generatedReports.get(reportId);
        if (pdfBytes == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"report-" + reportId + ".pdf\"")
                .body(pdfBytes);
    }
}
