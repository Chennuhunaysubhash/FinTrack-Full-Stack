package com.fintrack.report.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Report generation request")
public record ReportRequest(
        @Schema(description = "Report start date", example = "2026-12-01")
        LocalDate startDate,

        @Schema(description = "Report end date", example = "2026-12-31")
        LocalDate endDate,

        @Schema(description = "Report format (PDF or CSV)", example = "PDF")
        String format
) {
}
