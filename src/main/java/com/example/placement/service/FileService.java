package com.example.placement.service;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class FileService {
    private final Path root = Paths.get("uploads");

    public FileService() throws IOException { Files.createDirectories(root); }

    public String store(MultipartFile file) throws IOException {
        String filename = StringUtils.cleanPath(file.getOriginalFilename());
        Path dest = root.resolve(filename);
        Files.copy(file.getInputStream(), dest);
        return dest.toString();
    }

    public File load(String path){ return new File(path); }
}
