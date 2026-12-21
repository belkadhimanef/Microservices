package com.petconnect.lostandfound.controller;

import com.petconnect.lostandfound.dto.PhotoResponse;
import com.petconnect.lostandfound.security.JwtPrincipal;
import com.petconnect.lostandfound.service.PhotoStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * REST controller for photo upload, retrieval, and deletion.
 *
 * <p>Photos are nested under their parent report:
 * <pre>
 *   POST   /api/signalements/{id}/photos          – upload a photo
 *   GET    /api/signalements/{id}/photos          – list photos for a report
 *   DELETE /api/photos/{photoId}                  – delete a photo by its own ID
 * </pre>
 *
 * <p>Upload and delete require authentication; listing is public.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Photos", description = "Photo management for reports")
public class PhotoController {

    private final PhotoStorageService photoStorageService;

    // ── Upload ────────────────────────────────────────────────────────────

    @PostMapping(
            value    = "/api/signalements/{signalementId}/photos",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a photo for a report",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<PhotoResponse> upload(
            @PathVariable Long signalementId,
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal JwtPrincipal principal) {

        PhotoResponse response = photoStorageService.store(signalementId, file, principal.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── List ──────────────────────────────────────────────────────────────

    @GetMapping("/api/signalements/{signalementId}/photos")
    @Operation(summary = "List photos for a report")
    public ResponseEntity<List<PhotoResponse>> list(@PathVariable Long signalementId) {
        return ResponseEntity.ok(photoStorageService.findBySignalement(signalementId));
    }

    // ── Delete ────────────────────────────────────────────────────────────

    @DeleteMapping("/api/photos/{photoId}")
    @Operation(summary = "Delete a photo",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> delete(
            @PathVariable Long photoId,
            @AuthenticationPrincipal JwtPrincipal principal) {

        photoStorageService.delete(photoId, principal.userId());
        return ResponseEntity.noContent().build();
    }
}
