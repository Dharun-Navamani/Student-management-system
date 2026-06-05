package com.example.placement.service;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileService {
    private final Path root;

    public FileService(@Value("${app.upload-dir:uploads}") String uploadDir) throws IOException {
        this.root = Paths.get(uploadDir);
        Files.createDirectories(root);
    }

    public String store(MultipartFile file) throws IOException {
        String filename = StringUtils.cleanPath(file.getOriginalFilename());
        if (!filename.toLowerCase().endsWith(".pdf")) {
            throw new RuntimeException("Only PDF resumes are allowed");
        }
        String storedName = UUID.randomUUID() + "-" + filename;
        Path dest = root.resolve(storedName).normalize();
        if (!dest.startsWith(root)) {
            throw new RuntimeException("Invalid file name");
        }
        Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);
        return dest.toString();
    }

    public File load(String path){ return new File(path); }
}
