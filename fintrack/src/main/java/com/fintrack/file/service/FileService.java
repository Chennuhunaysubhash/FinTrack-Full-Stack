package com.fintrack.file.service;

import com.fintrack.file.document.FileMetadata;
import com.fintrack.file.dto.FileInfo;
import com.fintrack.file.dto.FileUploadResponse;
import com.fintrack.file.repository.FileMetadataRepository;
import com.fintrack.transaction.document.Transaction;
import com.fintrack.transaction.repository.TransactionRepository;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.mongodb.client.gridfs.model.GridFSFile;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class FileService {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB

    private static final List<String> ALLOWED_CONTENT_TYPES = List.of(
            "application/pdf",
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/webp",
            "text/plain"
    );

    private final GridFsTemplate gridFsTemplate;
    private final FileMetadataRepository fileMetadataRepository;
    private final TransactionRepository transactionRepository;

    public FileService(GridFsTemplate gridFsTemplate,
                       FileMetadataRepository fileMetadataRepository,
                       TransactionRepository transactionRepository) {
        this.gridFsTemplate = gridFsTemplate;
        this.fileMetadataRepository = fileMetadataRepository;
        this.transactionRepository = transactionRepository;
    }

    public FileUploadResponse uploadFile(MultipartFile file, String userId, String transactionId) throws IOException {
        validateFile(file);

        // Verify transaction exists and belongs to user (if transactionId provided)
        if (transactionId != null) {
            Optional<Transaction> transaction = transactionRepository.findByIdAndUserId(transactionId, userId);
            if (transaction.isEmpty()) {
                throw new IllegalArgumentException("Transaction not found or access denied");
            }
        }

        String originalFilename = sanitizeFileName(file.getOriginalFilename());
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

        // Store file in GridFS
        Object gridFsFileId = gridFsTemplate.store(
                file.getInputStream(),
                originalFilename,
                contentType
        );

        // Save metadata
        FileMetadata metadata = new FileMetadata(
                userId,
                transactionId,
                gridFsFileId.toString(),
                originalFilename,
                contentType,
                file.getSize()
        );
        FileMetadata saved = fileMetadataRepository.save(metadata);

        return new FileUploadResponse(
                saved.getId(),
                saved.getOriginalFilename(),
                saved.getContentType(),
                saved.getFileSize(),
                saved.getTransactionId(),
                saved.getUploadedAt()
        );
    }

    public Optional<FileInfo> getFileInfo(String fileId, String userId) {
        return fileMetadataRepository.findByIdAndUserId(fileId, userId)
                .map(this::toFileInfo);
    }

    public Optional<GridFsResource> downloadFile(String fileId, String userId) {
        Optional<FileMetadata> metadata = fileMetadataRepository.findByIdAndUserId(fileId, userId);
        if (metadata.isEmpty()) {
            return Optional.empty();
        }

        String gridFsFileId = metadata.get().getGridFsFileId();
        Query query = new Query(Criteria.where("_id").is(gridFsFileId));
        com.mongodb.client.gridfs.model.GridFSFile gridFSFile = gridFsTemplate.findOne(query);
        if (gridFSFile == null) {
            return Optional.empty();
        }
        GridFsResource resource = gridFsTemplate.getResource(gridFSFile);

        return Optional.ofNullable(resource);
    }

    public boolean deleteFile(String fileId, String userId) {
        Optional<FileMetadata> metadata = fileMetadataRepository.findByIdAndUserId(fileId, userId);
        if (metadata.isEmpty()) {
            return false;
        }

        // Delete from GridFS
        String gridFsFileId = metadata.get().getGridFsFileId();
        Query query = new Query(Criteria.where("_id").is(gridFsFileId));
        gridFsTemplate.delete(query);

        // Delete metadata
        fileMetadataRepository.deleteByIdAndUserId(fileId, userId);
        return true;
    }

    public List<FileInfo> getFilesByTransaction(String transactionId, String userId) {
        // Verify transaction belongs to user (if transactionId provided)
        if (transactionId != null) {
            Optional<Transaction> transaction = transactionRepository.findByIdAndUserId(transactionId, userId);
            if (transaction.isEmpty()) {
                throw new IllegalArgumentException("Transaction not found or access denied");
            }
        }

        return fileMetadataRepository.findByUserId(userId, org.springframework.data.domain.Pageable.unpaged()).getContent()
                .stream()
                .filter(m -> transactionId == null || transactionId.equals(m.getTransactionId()))
                .map(this::toFileInfo)
                .collect(Collectors.toList());
    }

    public boolean fileExists(String fileId, String userId) {
        return fileMetadataRepository.existsByIdAndUserId(fileId, userId);
    }

    private void validateFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds 10 MB limit");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("File type not allowed: " + contentType);
        }
    }

    private String sanitizeFileName(String filename) {
        if (filename == null) {
            return "unnamed-file";
        }
        // Remove path components and dangerous characters
        String sanitized = filename.replaceAll("[^a-zA-Z0-9._-]", "_");
        return sanitized.isEmpty() ? "unnamed-file" : sanitized;
    }

    private FileInfo toFileInfo(FileMetadata metadata) {
        return new FileInfo(
                metadata.getId(),
                metadata.getOriginalFilename(),
                metadata.getContentType(),
                metadata.getFileSize(),
                metadata.getTransactionId(),
                metadata.getUploadedAt()
        );
    }
}
