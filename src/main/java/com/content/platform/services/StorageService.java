package com.content.platform.services;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class StorageService {

    private static final String UPLOAD_DIR = "uploads";

    public String save(MultipartFile file) throws IOException {
        String filename = generateFilename(file.getOriginalFilename());

        Path uploadDir = Paths.get(UPLOAD_DIR);
        Files.createDirectories(uploadDir);

        Path path = uploadDir.resolve(filename);

        Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

        return filename;
    }

    public void delete(String filename) throws IOException {
        Path path = Paths.get("uploads").resolve(filename);

        Files.deleteIfExists(path);
    }

    private String generateFilename(String originalName) {
        return UUID.randomUUID() + "_" + originalName;
    }
}