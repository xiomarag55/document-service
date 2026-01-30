package org.docverify.service;

import org.docverify.client.AiClient;
import org.docverify.client.BlockchainClient;
import org.docverify.exception.DocumentNotFoundException;
import org.docverify.exception.FileAccessException;
import org.docverify.exception.FileNotFoundException;
import org.docverify.model.Document;
import org.docverify.repository.DocumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.Resource;


import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DocumentServiceTest {

    @Mock
    private DocumentRepository repository;
    @Mock
    private StorageService storageService;
    @Mock
    private HashService hashService;
    @Mock
    private BlockchainClient blockchainClient;
    @Mock
    private AiClient aiClient;
    @Mock
    private FileSystemService fileSystemService;
    private DocumentService documentService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        documentService = new DocumentService(repository,
                storageService,
                hashService,
                blockchainClient,
                aiClient);
    }

    @Test
    void shouldLoadDocumentSuccessfully() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        Path file = Files.createFile(tempDir.resolve("test.pdf"));

        Document document = new Document();
        document.setId(id);
        document.setStoragePath(file.toString());

        when(repository.findById(id)).thenReturn(Optional.of(document));

        // Act
        Resource resource = documentService.loadDocument(id);

        // Assert
        assertNotNull(resource);
        assertTrue(resource.exists());
        verify(repository).findById(id);
    }

    @Test
    void shouldThrowExceptionWhenDocumentNotFound() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                DocumentNotFoundException.class,
                () -> documentService.loadDocument(id)
        );
    }

    @Test
    void shouldThrowExceptionWhenFileDoesNotExist() {
        // Arrange
        UUID id = UUID.randomUUID();

        Document document = new Document();
        document.setId(id);
        document.setStoragePath(tempDir.resolve("missing.pdf").toString());

        when(repository.findById(id)).thenReturn(Optional.of(document));

        // Act & Assert
        assertThrows(
                FileNotFoundException.class,
                () -> documentService.loadDocument(id)
        );
    }

    @Test
    void shouldThrowExceptionWhenFileIsNotReadable() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        Path file = Files.createFile(tempDir.resolve("private.pdf"));

        Document document = new Document();
        document.setId(id);
        document.setStoragePath(file.toString());

        when(repository.findById(id)).thenReturn(Optional.of(document));
        when(fileSystemService.isReadable(file)).thenReturn(false);


        // Act & Assert
        assertThrows(
                FileAccessException.class,
                () -> documentService.loadDocument(id)
        );
    }
}
