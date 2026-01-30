package org.docverify.client;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AiClient {

    public void processDocument(MultipartFile file) {
        // Simulación de OCR
        System.out.println("Documento enviado a AI Service para OCR");
    }
}