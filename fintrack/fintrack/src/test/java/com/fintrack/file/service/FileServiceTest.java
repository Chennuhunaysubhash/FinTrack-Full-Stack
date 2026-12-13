package com.fintrack.file.service;

import com.fintrack.file.document.FileMetadata;
import com.fintrack.file.dto.FileInfo;
import com.fintrack.file.dto.FileUploadResponse;
import com.fintrack.file.repository.FileMetadataRepository;
import com.fintrack.transaction.document.Transaction;
import com.fintrack.transaction.repository.TransactionRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class FileServiceTest {

    private GridFsTemplate gridFsTemplate;
    private FileMetadataRepository fileMetadataRepository;
    private TransactionRepository transactionRepository;
    private FileService fileService;

    @BeforeEach
    void setUp() {
        gridFsTemplate = mock(GridFsTemplate.class);
        fileMetadataRepository = mock(FileMetadataRepository.class);
        transactionRepository = mock(TransactionRepository.class);
        fileService = new FileService(gridFsTemplate, fileMetadataRepository, transactionRepository);
    }

    @Test
    void uploadFile_shouldStoreAndReturnResponse() throws IOException {
        String userId = "user1";
        String transactionId = "txn1";
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("receipt.pdf");
        when(file.getContentType()).thenReturn("application/pdf");
        when(file.getSize()).thenReturn(1024L);
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));

        Transaction transaction = new Transaction(userId, null, null, null, null, null, null, null);
        transaction.setId(transactionId);
        when(transactionRepository.findByIdAndUserId(transactionId, userId))
                .thenReturn(Optional.of(transaction));

        ObjectId objectId = new ObjectId();
        String gridFsFileId = objectId.toHexString();
        when(gridFsTemplate.store(any(), anyString(), anyString())).thenReturn(objectId);
        FileMetadata saved = new FileMetadata(userId, transactionId, gridFsFileId,
                "receipt.pdf", "application/pdf", 1024L);
        saved.setId("file1");
        saved.setUploadedAt(Instant.now());
        when(fileMetadataRepository.save(any(FileMetadata.class))).thenReturn(saved);

        FileUploadResponse response = fileService.uploadFile(file, userId, transactionId);

        assertNotNull(response);
        assertEquals("file1", response.fileId());
        assertEquals("receipt.pdf", response.originalFilename());
        assertEquals("application/pdf", response.contentType());
        assertEquals(1024L, response.fileSize());
        verify(gridFsTemplate).store(any(), anyString(), anyString());
    }

    @Test
    void uploadFile_fileTooLarge_shouldThrow() throws IOException {
        String userId = "user1";
        MultipartFile file = mock(MultipartFile.class);
        when(file.getSize()).thenReturn((long) (11 * 1024 * 1024)); // 11 MB

        assertThrows(IllegalArgumentException.class,
                () -> fileService.uploadFile(file, userId, null));
    }

    @Test
    void uploadFile_invalidContentType_shouldThrow() throws IOException {
        String userId = "user1";
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("file.exe");
        when(file.getContentType()).thenReturn("application/exe");
        when(file.getSize()).thenReturn(1024L);
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));

        assertThrows(IllegalArgumentException.class,
                () -> fileService.uploadFile(file, userId, null));
    }

    @Test
    void uploadFile_transactionNotFound_shouldThrow() throws IOException {
        String userId = "user1";
        String transactionId = "txn1";
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("receipt.pdf");
        when(file.getContentType()).thenReturn("application/pdf");
        when(file.getSize()).thenReturn(1024L);
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));

        when(transactionRepository.findByIdAndUserId(transactionId, userId))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> fileService.uploadFile(file, userId, transactionId));
    }

    @Test
    void getFileInfo_shouldReturnInfoWhenOwner() {
        String userId = "user1";
        String fileId = "file1";
        FileMetadata metadata = new FileMetadata(userId, "txn1", "gridfs1",
                "receipt.pdf", "application/pdf", 1024L);
        metadata.setId(fileId);
        metadata.setUploadedAt(Instant.now());

        when(fileMetadataRepository.findByIdAndUserId(fileId, userId)).thenReturn(Optional.of(metadata));

        Optional<FileInfo> result = fileService.getFileInfo(fileId, userId);

        assertTrue(result.isPresent());
        assertEquals(fileId, result.get().fileId());
        assertEquals("receipt.pdf", result.get().originalFilename());
    }

    @Test
    void getFileInfo_shouldReturnEmptyWhenNotOwner() {
        String userId = "user1";
        String fileId = "file1";

        when(fileMetadataRepository.findByIdAndUserId(fileId, userId)).thenReturn(Optional.empty());

        Optional<FileInfo> result = fileService.getFileInfo(fileId, userId);

        assertFalse(result.isPresent());
    }

    @Test
    void deleteFile_shouldDeleteGridFsAndMetadata() {
        String userId = "user1";
        String fileId = "file1";
        FileMetadata metadata = new FileMetadata(userId, null, "gridfs1",
                "receipt.pdf", "application/pdf", 1024L);
        metadata.setId(fileId);

        when(fileMetadataRepository.findByIdAndUserId(fileId, userId)).thenReturn(Optional.of(metadata));

        boolean result = fileService.deleteFile(fileId, userId);

        assertTrue(result);
        verify(gridFsTemplate).delete(any());
        verify(fileMetadataRepository).deleteByIdAndUserId(fileId, userId);
    }

    @Test
    void deleteFile_shouldReturnFalseWhenNotOwner() {
        String userId = "user1";
        String fileId = "file1";

        when(fileMetadataRepository.findByIdAndUserId(fileId, userId)).thenReturn(Optional.empty());

        boolean result = fileService.deleteFile(fileId, userId);

        assertFalse(result);
        verify(gridFsTemplate, never()).delete(any());
    }

    @Test
    void getFilesByTransaction_shouldReturnFiles() {
        String userId = "user1";
        String transactionId = "txn1";
        FileMetadata metadata = new FileMetadata(userId, transactionId, "gridfs1",
                "receipt.pdf", "application/pdf", 1024L);
        metadata.setId("file1");
        metadata.setUploadedAt(Instant.now());

        Transaction transaction = new Transaction(userId, null, null, null, null, null, null, null);
        transaction.setId(transactionId);
        when(transactionRepository.findByIdAndUserId(transactionId, userId)).thenReturn(Optional.of(transaction));
        when(fileMetadataRepository.findByUserId(eq(userId), any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(metadata)));
        when(fileMetadataRepository.findByTransactionId(transactionId)).thenReturn(List.of(metadata));

        List<FileInfo> result = fileService.getFilesByTransaction(transactionId, userId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("file1", result.get(0).fileId());
    }

    @Test
    void fileExists_shouldReturnTrueWhenExists() {
        String userId = "user1";
        String fileId = "file1";

        when(fileMetadataRepository.existsByIdAndUserId(fileId, userId)).thenReturn(true);

        assertTrue(fileService.fileExists(fileId, userId));
    }
}
