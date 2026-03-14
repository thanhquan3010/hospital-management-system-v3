package com.hospital.service;

import com.hospital.config.FileStorageConfig;
import com.hospital.dto.FileUploadResponse;
import com.hospital.entity.FileMetadata;
import com.hospital.repository.FileMetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileStorageService {

    private final FileStorageConfig fileStorageConfig;
    private final FileMetadataRepository fileMetadataRepository;

    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp",
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain"
    );
    private static final Map<String, List<String>> ALLOWED_EXTENSIONS = Map.of(
            "image/jpeg", List.of("jpg", "jpeg"),
            "image/png", List.of("png"),
            "image/gif", List.of("gif"),
            "image/webp", List.of("webp"),
            "application/pdf", List.of("pdf"),
            "application/msword", List.of("doc"),
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document", List.of("docx"),
            "text/plain", List.of("txt")
    );

    public FileUploadResponse storeFile(MultipartFile file, String uploadedBy) {
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() != null
                ? file.getOriginalFilename() : "unknown");
        byte[] fileBytes = validateFile(file, originalFilename);
        String extension = getFileExtension(originalFilename);
        String storedName = UUID.randomUUID().toString() + extension;

        try {
            Path targetLocation = fileStorageConfig.getUploadPath().resolve(storedName);
            Files.write(targetLocation, fileBytes);

            FileMetadata metadata = FileMetadata.builder()
                    .originalName(originalFilename)
                    .storedName(storedName)
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .uploadedBy(uploadedBy)
                    .build();

            metadata = fileMetadataRepository.save(metadata);

            log.info("File stored: {} -> {} by {}", originalFilename, storedName, uploadedBy);

            return FileUploadResponse.builder()
                    .id(metadata.getId())
                    .url(metadata.getContentType() != null && metadata.getContentType().startsWith("image/")
                            ? "/api/files/public/" + storedName
                            : "/api/files/" + storedName)
                    .filename(originalFilename)
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .build();
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + originalFilename, e);
        }
    }

    public Resource loadFileAsResource(String filename) {
        try {
            Path filePath = fileStorageConfig.getUploadPath().resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("File not found: " + filename);
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("File not found: " + filename, e);
        }
    }

    public FileMetadata getFileMetadata(String storedName) {
        return fileMetadataRepository.findByStoredName(storedName)
                .orElseThrow(() -> new RuntimeException("File metadata not found for: " + storedName));
    }

    private byte[] validateFile(MultipartFile file, String originalFilename) {
        if (file.isEmpty()) {
            throw new RuntimeException("Cannot upload empty file");
        }

        if (file.getSize() > fileStorageConfig.getMaxSize()) {
            throw new RuntimeException("File size exceeds maximum limit of "
                    + (fileStorageConfig.getMaxSize() / 1024 / 1024) + "MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new RuntimeException("File type not allowed: " + contentType
                    + ". Allowed types: images (JPEG, PNG, GIF, WebP), PDF, Word docs, text files");
        }

        String extension = getFileExtension(originalFilename);
        String normalizedExtension = extension.startsWith(".")
                ? extension.substring(1).toLowerCase(Locale.ROOT)
                : extension.toLowerCase(Locale.ROOT);
        List<String> allowedExtensions = ALLOWED_EXTENSIONS.get(contentType);
        if (allowedExtensions == null || !allowedExtensions.contains(normalizedExtension)) {
            throw new RuntimeException("File extension does not match declared file type");
        }

        try {
            byte[] bytes = file.getBytes();
            if (!matchesSignature(contentType, bytes)) {
                throw new RuntimeException("File signature does not match the declared file type");
            }
            return bytes;
        } catch (IOException e) {
            throw new RuntimeException("Failed to inspect uploaded file", e);
        }
    }

    private String getFileExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return dotIndex >= 0 ? filename.substring(dotIndex) : "";
    }

    private boolean matchesSignature(String contentType, byte[] bytes) {
        if (bytes.length == 0) {
            return false;
        }

        return switch (contentType) {
            case "image/jpeg" -> startsWith(bytes, 0xFF, 0xD8, 0xFF);
            case "image/png" -> startsWith(bytes, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A);
            case "image/gif" -> startsWithAscii(bytes, "GIF8");
            case "image/webp" -> startsWithAscii(bytes, "RIFF") && containsAsciiAt(bytes, 8, "WEBP");
            case "application/pdf" -> startsWithAscii(bytes, "%PDF-");
            case "application/msword" -> startsWith(bytes, 0xD0, 0xCF, 0x11, 0xE0, 0xA1, 0xB1, 0x1A, 0xE1);
            case "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> startsWithAscii(bytes,
                    "PK");
            case "text/plain" -> looksLikeText(bytes);
            default -> false;
        };
    }

    private boolean startsWith(byte[] bytes, int... signature) {
        if (bytes.length < signature.length) {
            return false;
        }
        for (int index = 0; index < signature.length; index++) {
            if ((bytes[index] & 0xFF) != signature[index]) {
                return false;
            }
        }
        return true;
    }

    private boolean startsWithAscii(byte[] bytes, String value) {
        return containsAsciiAt(bytes, 0, value);
    }

    private boolean containsAsciiAt(byte[] bytes, int offset, String value) {
        byte[] ascii = value.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        if (bytes.length < offset + ascii.length) {
            return false;
        }
        for (int index = 0; index < ascii.length; index++) {
            if (bytes[offset + index] != ascii[index]) {
                return false;
            }
        }
        return true;
    }

    private boolean looksLikeText(byte[] bytes) {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes)) {
            String guessedContentType = java.net.URLConnection.guessContentTypeFromStream(inputStream);
            if (guessedContentType != null && !guessedContentType.startsWith("text/")) {
                return false;
            }
        } catch (IOException ignored) {
            return false;
        }

        for (byte value : bytes) {
            if (value == 0) {
                return false;
            }
        }
        return true;
    }
}
