package org.docverify.service;


import org.docverify.exception.DocumentErrorProcessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class StorageService {

    @Value("${storage.path}")
    private String storagePath;


    public String store(MultipartFile file) {
        try {
            Files.createDirectories(Path.of(storagePath));

            String filePath = storagePath + UUID.randomUUID() + "_" + file.getOriginalFilename();
            Files.write(Path.of(filePath), file.getBytes());

            return filePath;
        } catch (IOException e) {
            throw new DocumentErrorProcessException("Error storing file: "+ e);
        }
    }


}
