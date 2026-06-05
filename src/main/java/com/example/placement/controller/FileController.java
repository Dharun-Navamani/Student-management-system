package com.example.placement.controller;

import com.example.placement.service.FileService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;

@RestController
@RequestMapping("/api/files")
public class FileController {
    private final FileService fileService;

    public FileController(FileService fileService) { this.fileService = fileService; }

    @GetMapping("/resume")
    public ResponseEntity<?> list() { return ResponseEntity.ok("Use direct path to resume"); }

    @GetMapping("/download")
    public ResponseEntity<FileSystemResource> download(String path){
        File f = fileService.load(path);
        if (!f.exists()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(new FileSystemResource(f));
    }
}
