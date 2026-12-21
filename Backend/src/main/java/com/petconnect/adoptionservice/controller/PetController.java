package com.petconnect.adoptionservice.controller;

import com.petconnect.adoptionservice.dto.request.CreatePetRequest;
import com.petconnect.adoptionservice.dto.request.UpdatePetRequest;
import com.petconnect.adoptionservice.dto.response.PetResponse;
import com.petconnect.adoptionservice.entity.enums.PetStatus;
import com.petconnect.adoptionservice.entity.enums.PetType;
import com.petconnect.adoptionservice.exception.ResourceNotFoundException;
import com.petconnect.adoptionservice.security.AuthenticatedUser;
import com.petconnect.adoptionservice.service.FileStorageService;
import com.petconnect.adoptionservice.service.PetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.List;

@Tag(name = "Pets", description = "Pet listing and management")
@RestController
@RequestMapping("/api/pets")
@RequiredArgsConstructor
public class PetController {

    private final PetService         petService;
    private final FileStorageService fileStorageService;

    // ── Browse all pets (paginated) ────────────────────────────────────────

    @Operation(summary = "Browse pets",
               description = "Returns a paginated list of pets. Defaults to AVAILABLE status if not specified.")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<PetResponse>> browsePets(
            @RequestParam(required = false) PetStatus status,
            @RequestParam(required = false) PetType type,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable,
            HttpServletRequest request) {

        return ResponseEntity.ok(petService.browsePets(status, type, pageable, request));
    }

    // ── Get single pet ─────────────────────────────────────────────────────

    @Operation(summary = "Get pet by ID")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PetResponse> getPetById(@PathVariable Long id,
                                                   HttpServletRequest request) {
        return ResponseEntity.ok(petService.getPetById(id, request));
    }

    // ── Shelter: view own listings ─────────────────────────────────────────

    @Operation(summary = "Get my pet listings",
               description = "Returns all pets listed by the authenticated shelter.")
    @GetMapping("/my")
    @PreAuthorize("hasRole('SHELTER')")
    public ResponseEntity<List<PetResponse>> getMyPets(
            @AuthenticationPrincipal AuthenticatedUser shelter,
            HttpServletRequest request) {

        return ResponseEntity.ok(petService.getMyPets(shelter, request));
    }

    // ── Shelter: create pet listing ────────────────────────────────────────

    @Operation(summary = "Create a pet listing",
               description = "SHELTER only. Accepts multipart/form-data with pet details and an optional image.")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('SHELTER')")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<PetResponse> createPet(
            @Valid @RequestPart("pet") CreatePetRequest petRequest,
            @RequestPart(value = "image", required = false) MultipartFile image,
            @AuthenticationPrincipal AuthenticatedUser shelter,
            HttpServletRequest request) {

        PetResponse response = petService.createPet(petRequest, image, shelter, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── Shelter: update pet listing ────────────────────────────────────────

    @Operation(summary = "Update a pet listing",
               description = "SHELTER only (must own the listing). All fields are optional.")
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('SHELTER')")
    public ResponseEntity<PetResponse> updatePet(
            @PathVariable Long id,
            @Valid @RequestPart("pet") UpdatePetRequest petRequest,
            @RequestPart(value = "image", required = false) MultipartFile image,
            @AuthenticationPrincipal AuthenticatedUser shelter,
            HttpServletRequest request) {

        return ResponseEntity.ok(petService.updatePet(id, petRequest, image, shelter, request));
    }

    // ── Delete pet listing ─────────────────────────────────────────────────

    @Operation(summary = "Delete a pet listing",
               description = "SHELTER (own listing) or ADMIN.")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SHELTER') or hasRole('ADMIN')")
    public ResponseEntity<Void> deletePet(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser caller) {

        petService.deletePet(id, caller);
        return ResponseEntity.noContent().build();
    }

    // ── Serve uploaded images ──────────────────────────────────────────────

    @Operation(summary = "Serve a pet image",
               description = "Returns the image file from the uploads directory. Public endpoint.")
    @GetMapping("/images/{filename:.+}")
    public ResponseEntity<Resource> serveImage(@PathVariable String filename) {
        Path filePath = fileStorageService.getUploadPath().resolve(filename).normalize();
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Image not found: " + filename);
            }

            String contentType = determineContentType(filename);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(resource);

        } catch (MalformedURLException e) {
            throw new ResourceNotFoundException("Image not found: " + filename);
        }
    }

    private String determineContentType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png"))  return "image/png";
        if (lower.endsWith(".gif"))  return "image/gif";
        if (lower.endsWith(".webp")) return "image/webp";
        return "image/jpeg"; // default
    }
}
