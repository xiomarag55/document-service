package org.docverify.model;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "UUID")
    private UUID id;
    @Column(nullable = false)
    private String fileName;
    @Column(nullable = false, length = 64)
    private String hash;
    @Column(nullable = false)
    private String storagePath;
    @Column(nullable = false)
    private LocalDateTime createdAt;
    @Column(nullable = false)
    private String status;
}
