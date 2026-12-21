package com.petconnect.adoptionservice.controller;

import com.petconnect.adoptionservice.dto.request.CreateAdoptionRequest;
import com.petconnect.adoptionservice.dto.response.AdoptionRequestResponse;
import com.petconnect.adoptionservice.security.AuthenticatedUser;
import com.petconnect.adoptionservice.service.AdoptionRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Adoption Requests", description = "Submit and manage pet adoption requests")
@RestController
@RequestMapping("/api/adoption-requests")
@RequiredArgsConstructor
public class AdoptionRequestController {

    private final AdoptionRequestService adoptionRequestService;

    // ── Submit ─────────────────────────────────────────────────────────────

    @Operation(summary = "Submit an adoption request",
               description = "USER role only. The pet must be AVAILABLE and the user must not have an active request for it.")
    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('VETERINARIAN')")
    public ResponseEntity<AdoptionRequestResponse> submitRequest(
            @Valid @RequestBody CreateAdoptionRequest dto,
            @AuthenticationPrincipal AuthenticatedUser applicant) {

        AdoptionRequestResponse response = adoptionRequestService.submitRequest(dto, applicant);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── Applicant: view own requests ───────────────────────────────────────

    @Operation(summary = "Get my adoption requests",
               description = "Returns all requests submitted by the authenticated user.")
    @GetMapping("/my")
    @PreAuthorize("hasRole('USER') or hasRole('VETERINARIAN')")
    public ResponseEntity<List<AdoptionRequestResponse>> getMyRequests(
            @AuthenticationPrincipal AuthenticatedUser applicant) {

        return ResponseEntity.ok(adoptionRequestService.getMyRequests(applicant));
    }

    // ── Shelter / Admin: view requests per pet ─────────────────────────────

    @Operation(summary = "Get all requests for a pet",
               description = "SHELTER (must own the pet) or ADMIN only.")
    @GetMapping("/pet/{petId}")
    @PreAuthorize("hasRole('SHELTER') or hasRole('ADMIN')")
    public ResponseEntity<List<AdoptionRequestResponse>> getRequestsForPet(
            @PathVariable Long petId,
            @AuthenticationPrincipal AuthenticatedUser caller) {

        return ResponseEntity.ok(adoptionRequestService.getRequestsForPet(petId, caller));
    }

    // ── Get single request ─────────────────────────────────────────────────

    @Operation(summary = "Get an adoption request by ID",
               description = "Accessible by the applicant, the pet's shelter, or ADMIN.")
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AdoptionRequestResponse> getRequestById(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser caller) {

        return ResponseEntity.ok(adoptionRequestService.getRequestById(id, caller));
    }

    // ── Approve ────────────────────────────────────────────────────────────

    @Operation(summary = "Approve an adoption request",
               description = "SHELTER only (must own the pet). Automatically rejects all other pending requests for the same pet.")
    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('SHELTER')")
    public ResponseEntity<AdoptionRequestResponse> approveRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser shelter) {

        return ResponseEntity.ok(adoptionRequestService.approveRequest(id, shelter));
    }

    // ── Reject ─────────────────────────────────────────────────────────────

    @Operation(summary = "Reject an adoption request",
               description = "SHELTER only (must own the pet). The pet returns to AVAILABLE if no other pending requests exist.")
    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasRole('SHELTER')")
    public ResponseEntity<AdoptionRequestResponse> rejectRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser shelter) {

        return ResponseEntity.ok(adoptionRequestService.rejectRequest(id, shelter));
    }

    // ── Cancel / Delete ────────────────────────────────────────────────────

    @Operation(summary = "Cancel or delete an adoption request",
               description = "Applicants can cancel their own PENDING requests. ADMIN can delete any request.")
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteRequest(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser caller) {

        adoptionRequestService.deleteRequest(id, caller);
        return ResponseEntity.noContent().build();
    }
}
