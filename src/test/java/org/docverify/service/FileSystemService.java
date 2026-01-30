package org.docverify.service;

import java.nio.file.Files;
import java.nio.file.Path;

public class FileSystemService {
    public boolean isReadable(Path path) {
        return Files.isReadable(path);
    }
}