package org.docverify.dto;

import lombok.Getter;

import java.util.UUID;

@Getter
public class DocumentResponse {
    private UUID id;
    private String fileName;
    private String hash;
    private String status;

    public DocumentResponse(UUID id, String fileName, String hash, String status) {
        this.id = id;
        this.fileName = fileName;
        this.hash = hash;
        this.status = status;
    }
}
