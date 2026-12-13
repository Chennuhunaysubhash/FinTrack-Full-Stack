package com.fintrack.file.controller;

import com.fintrack.file.dto.FileInfo;
import com.fintrack.file.dto.FileUploadResponse;
import com.fintrack.file.service.FileService;
import com.fintrack.common.dto.ApiResponse;
import com.fintrack.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Tag(name = "Files", description = "GridFS file upload, download, and management")
@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @Operation(
            summary = "Upload a file",
            description = "Uploads a file (receipt, invoice, etc.) and optionally associates it with a transaction",
            tags = {"Files"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "File uploaded successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid file (size exceeds limit or unsupported type)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token")
    })
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse> uploadFile(@AuthenticationPrincipal SecurityUser securityUser,
                                                   @Parameter(description = "File to upload", required = true)
                                                   @RequestParam("file") MultipartFile file,
                                                   @Parameter(description = "Associated transaction ID (optional)")
                                                   @RequestParam(required = false) String transactionId) {
        try {
            FileUploadResponse response = fileService.uploadFile(file, securityUser.getId(), transactionId);
            return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED)
                    .body(ApiResponse.success("File uploaded successfully", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to upload file: " + e.getMessage()));
        }
    }

    @Operation(
            summary = "Download a file",
            description = "Downloads a file by its ID (must belong to authenticated user)",
            tags = {"Files"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "File downloaded successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE)),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "File not found or access denied")
    })
    @GetMapping("/{fileId}")
    public ResponseEntity<?> downloadFile(@AuthenticationPrincipal SecurityUser securityUser,
                                           @Parameter(description = "File ID", example = "507f1f77bcf86cd799439017")
                                            @PathVariable String fileId) {
        try {
            return fileService.downloadFile(fileId, securityUser.getId())
                    .map(resource -> {
                        String filename = resource.getFilename() != null
                                ? resource.getFilename()
                                : "file";
                        String contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
                        return ResponseEntity.ok()
                                .contentType(MediaType.parseMediaType(contentType))
                                .header(HttpHeaders.CONTENT_DISPOSITION,
                                        "attachment; filename=\"" + filename + "\"")
                                .body(resource);
                    })
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Operation(
            summary = "Delete a file",
            description = "Deletes a file by its ID (must belong to authenticated user)",
            tags = {"Files"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "File deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized - missing or invalid token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "File not found or access denied")
    })
    @DeleteMapping("/{fileId}")
    public ResponseEntity<ApiResponse> deleteFile(@AuthenticationPrincipal SecurityUser securityUser,
                                                   @Parameter(description = "File ID", example = "507f1f77bcf86cd799439017")
                                                    @PathVariable String fileId) {
        try {
            boolean deleted = fileService.deleteFile(fileId, securityUser.getId());
            if (deleted) {
                return ResponseEntity.ok(ApiResponse.success("File deleted successfully"));
            }
            return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("File not found or access denied"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @Operation(
            summary = "Get files by transaction",
            description = "Retrieves all files associated with a specific transaction",
            tags = {"Files"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<ApiResponse> getFilesByTransaction(@AuthenticationPrincipal SecurityUser securityUser,
                                                              @Parameter(description = "Transaction ID", example = "507f1f77bcf86cd799439013")
                                                               @PathVariable String transactionId,
                                                              @PageableDefault(size = 20) Pageable pageable) {
        try {
            List<FileInfo> files = fileService.getFilesByTransaction(transactionId, securityUser.getId());
            return ResponseEntity.ok(ApiResponse.success("Files retrieved", files));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @Operation(
            summary = "Get user's files",
            description = "Retrieves all files uploaded by the authenticated user",
            tags = {"Files"},
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @GetMapping
    public ResponseEntity<ApiResponse> getUserFiles(@AuthenticationPrincipal SecurityUser securityUser,
                                                     @PageableDefault(size = 20) Pageable pageable) {
        List<FileInfo> files = fileService.getFilesByTransaction(null, securityUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Files retrieved", files));
    }
}
