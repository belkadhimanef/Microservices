package com.petconnect.lostandfound.service;

import com.petconnect.lostandfound.config.StorageProperties;
import com.petconnect.lostandfound.dto.PhotoResponse;
import com.petconnect.lostandfound.entity.Photo;
import com.petconnect.lostandfound.exception.AccessDeniedException;
import com.petconnect.lostandfound.exception.InvalidFileException;
import com.petconnect.lostandfound.exception.PhotoNotFoundException;
import com.petconnect.lostandfound.repository.PhotoRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Handles photo file storage and the corresponding database records.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Validate MIME type (JPEG, PNG, WebP) and size (max 5 MB).</li>
 *   <li>Write the file to the local upload directory with a UUID filename.</li>
 *   <li>Persist a {@link Photo} row that links the file URL to its report.</li>
 *   <li>Enforce ownership before deletion.</li>
 * </ul>
 *
 * <p>Files are served by the static resource handler registered in
 * {@link com.petconnect.lostandfound.config.WebMvcConfig}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PhotoStorageService {

    private static final long   MAX_SIZE_BYTES    = 5 * 1024 * 1024L; // 5 MB
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp");

    private final PhotoRepository    photoRepository;
    private final SignalementService signalementService;
    private final SignalementMapper  mapper;
    private final StorageProperties  storageProperties;

    private Path uploadPath;

    /** Creates the upload directory at startup if it does not exist. */
    @PostConstruct
    public void init() {
        uploadPath = Paths.get(storageProperties.getUploadDir()).toAbsolutePath();
        try {
            Files.createDirectories(uploadPath);
            log.info("Photo upload directory: {}", uploadPath);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create upload directory", e);
        }
    }

    // ── Upload ────────────────────────────────────────────────────────────

    /**
     * Validates and stores one image file, then creates the Photo DB record.
     *
     * @param signalementId the report to attach the photo to
     * @param file          the uploaded file
     * @param currentUserId the authenticated user – must own the report
     * @return the saved photo metadata
     */
    public PhotoResponse store(Long signalementId, MultipartFile file, Long currentUserId) {
        // Ownership check
        var signalement = signalementService.getOrThrow(signalementId);
        if (!signalement.getUtilisateurId().equals(currentUserId)) {
            throw new AccessDeniedException();
        }

        // Validation
        validateFile(file);

        // Determine extension and build a unique filename
        String extension  = extensionFrom(file.getContentType());
        String filename   = UUID.randomUUID() + "." + extension;
        Path   targetPath = uploadPath.resolve(filename);

        try {
            Files.copy(file.getInputStream(), targetPath);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store file: " + filename, e);
        }

        // Build the public URL that the client can use to download the image
        String url = storageProperties.getBaseUrl() + "/uploads/" + filename;

        Photo photo = Photo.builder()
                .url(url)
                .signalement(signalement)
                .build();

        Photo saved = photoRepository.save(photo);
        log.debug("Stored photo id={} for signalement id={}", saved.getId(), signalementId);
        return mapper.toPhotoResponse(saved);
    }

    // ── Read ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<PhotoResponse> findBySignalement(Long signalementId) {
        // Verify the report exists (throws 404 if not)
        signalementService.getOrThrow(signalementId);
        return photoRepository.findBySignalementId(signalementId)
                .stream().map(mapper::toPhotoResponse).toList();
    }

    // ── Delete ────────────────────────────────────────────────────────────

    /**
     * Removes a photo from disk and from the database.
     *
     * @param photoId       the photo to remove
     * @param currentUserId must own the report the photo belongs to
     */
    public void delete(Long photoId, Long currentUserId) {
        Photo photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new PhotoNotFoundException(photoId));

        if (!photo.getSignalement().getUtilisateurId().equals(currentUserId)) {
            throw new AccessDeniedException();
        }

        // Remove the physical file; log but do not fail if it is already gone
        try {
            String filename = photo.getUrl().substring(photo.getUrl().lastIndexOf('/') + 1);
            Path   filePath = uploadPath.resolve(filename);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.warn("Could not delete file for photo id={}: {}", photoId, e.getMessage());
        }

        photoRepository.delete(photo);
        log.debug("Deleted photo id={}", photoId);
    }

    // ── Validation helpers ────────────────────────────────────────────────

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File is empty");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new InvalidFileException("File exceeds the 5 MB limit");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new InvalidFileException(
                    "Unsupported file type. Allowed: JPEG, PNG, WebP");
        }
    }

    private String extensionFrom(String contentType) {
        return switch (contentType) {
            case "image/jpeg" -> "jpg";
            case "image/png"  -> "png";
            case "image/webp" -> "webp";
            default           -> "bin";
        };
    }
}
