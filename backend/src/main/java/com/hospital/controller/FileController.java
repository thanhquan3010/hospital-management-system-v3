package com.hospital.controller;

import com.hospital.dto.FileUploadResponse;
import com.hospital.entity.FileMetadata;
import com.hospital.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<FileUploadResponse> uploadFile(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        String uploadedBy = authentication != null ? authentication.getName() : "anonymous";
        FileUploadResponse response = fileStorageService.storeFile(file, uploadedBy);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        Resource resource = fileStorageService.loadFileAsResource(filename);
        FileMetadata metadata = fileStorageService.getFileMetadata(filename);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(metadata.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + metadata.getOriginalName() + "\"")
                .body(resource);
    }

    @GetMapping("/public/{filename:.+}")
    public ResponseEntity<Resource> servePublicImage(@PathVariable String filename) {
        Resource resource = fileStorageService.loadFileAsResource(filename);
        FileMetadata metadata = fileStorageService.getFileMetadata(filename);
        if (metadata.getContentType() == null || !metadata.getContentType().startsWith("image/")) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(metadata.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + metadata.getOriginalName() + "\"")
                .body(resource);
    }
}
