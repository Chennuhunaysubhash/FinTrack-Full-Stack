package com.fintrack.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Report generation response")
public record ReportResponse(
        @Schema(description = "Report ID", example = "507f1f77bcf86cd799439016")
        String reportId,

        @Schema(description = "Report format", example = "PDF")
        String format,

        @Schema(description = "Report generation timestamp", example = "2026-12-10T10:00:00Z")
        Instant generatedAt,

        @Schema(description = "Report start date", example = "2026-12-01")
        LocalDate startDate,

        @Schema(description = "Report end date", example = "2026-12-31")
        LocalDate endDate,

        @Schema(description = "Report download URL", example = "/api/reports/download/507f1f77bcf86cd799439016")
        String downloadUrl
) {
}
