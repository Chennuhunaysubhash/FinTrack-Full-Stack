package com.fintrack.file.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "File upload response")
public record FileUploadResponse(
        @Schema(description = "File ID", example = "507f1f77bcf86cd799439017")
        String fileId,

        @Schema(description = "Original filename", example = "receipt.pdf")
        String originalFilename,

        @Schema(description = "File content type", example = "application/pdf")
        String contentType,

        @Schema(description = "File size in bytes", example = "102400")
        Long fileSize,

        @Schema(description = "Associated transaction ID", example = "507f1f77bcf86cd799439013")
        String transactionId,

        @Schema(description = "Upload timestamp", example = "2026-12-10T10:00:00Z")
        Instant uploadedAt
) {
}
