package org.docverify.service;

import org.docverify.client.AiClient;
import org.docverify.client.BlockchainClient;
import org.docverify.dto.DocumentResponse;
import org.docverify.exception.DocumentErrorProcessException;
import org.docverify.exception.DocumentNotFoundException;
import org.docverify.exception.FileAccessException;
import org.docverify.exception.FileNotFoundException;
import org.docverify.model.Document;
import org.docverify.repository.DocumentRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository repository;
    private final StorageService storageService;
    private final HashService hashService;
    private final BlockchainClient blockchainClient;
    private final AiClient aiClient;

    public DocumentService(
            DocumentRepository repository,
            StorageService storageService,
            HashService hashService,
            BlockchainClient blockchainClient,
            AiClient aiClient
    ) {
        this.repository = repository;
        this.storageService = storageService;
        this.hashService = hashService;
        this.blockchainClient = blockchainClient;
        this.aiClient = aiClient;
    }

    public DocumentResponse upload(MultipartFile file) {
        try {
            String storagePath = storageService.store(file);
            String hash = hashService.generateHash(file.getBytes());

            Document document = new Document();
            document.setFileName(file.getOriginalFilename());
            document.setHash(hash);
            document.setStoragePath(storagePath);
            document.setCreatedAt(LocalDateTime.now());
            document.setStatus("UPLOADED");

            Document saved = repository.save(document);

            blockchainClient.registerHash(saved.getId(), hash);
            aiClient.processDocument(file);

            return new DocumentResponse(
                    saved.getId(),
                    saved.getFileName(),
                    saved.getHash(),
                    saved.getStatus()
            );

        } catch (IOException e) {
            throw new DocumentErrorProcessException("Error processing document: "+e);
        }
    }

    public Resource loadDocument(UUID id) {
        Document document = repository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException("File not found"));

        Path path = Paths.get(document.getStoragePath());

        if (!Files.exists(path)) {
            throw new FileNotFoundException("The file does not exist on the system");
        }

        if (!Files.isReadable(path)) {
            throw new FileAccessException("The file does not have read permissions");
        }

        try {
            return new UrlResource(path.toUri());
        } catch (MalformedURLException e) {
            throw new FileAccessException("Invalid file path: "+ e);
        }
    }

}
