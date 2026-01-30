package org.docverify.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class DocumentRequest {
    private MultipartFile file;
}
