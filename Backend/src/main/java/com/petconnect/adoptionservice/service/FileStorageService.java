package com.petconnect.adoptionservice.service;

import com.petconnect.adoptionservice.config.FileStorageProperties;
import com.petconnect.adoptionservice.exception.BusinessRuleException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * Saves uploaded pet images to the configured upload directory.
 * Returns the relative path stored on the Pet entity.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );

    private final FileStorageProperties properties;

    private Path uploadPath;

    @PostConstruct
    public void init() {
        uploadPath = Paths.get(properties.getUploadDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadPath);
            log.info("Upload directory ready: {}", uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory: " + uploadPath, e);
        }
    }

    /**
     * Stores the file with a UUID-based name to avoid collisions.
     *
     * @return relative path, e.g. "uploads/a1b2c3.jpg"
     */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("Image file must not be empty");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BusinessRuleException(
                    "Unsupported image type. Allowed: JPEG, PNG, WEBP, GIF");
        }

        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "image");
        String extension = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = originalFilename.substring(dotIndex); // e.g. ".jpg"
        }

        String filename = UUID.randomUUID() + extension;
        Path target = uploadPath.resolve(filename);

        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            log.debug("Stored image: {}", target);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store image file: " + filename, e);
        }

        // Return relative path: "uploads/<filename>"
        return properties.getUploadDir() + "/" + filename;
    }

    /**
     * Deletes the file at the given relative path if it exists.
     */
    public void delete(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) return;

        String filename = Paths.get(relativePath).getFileName().toString();
        Path target = uploadPath.resolve(filename);

        try {
            Files.deleteIfExists(target);
            log.debug("Deleted image: {}", target);
        } catch (IOException e) {
            log.warn("Could not delete image {}: {}", target, e.getMessage());
        }
    }

    public Path getUploadPath() {
        return uploadPath;
    }
}
