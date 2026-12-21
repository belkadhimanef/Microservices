package com.petconnect.lostandfound.controller;

import com.petconnect.lostandfound.dto.*;
import com.petconnect.lostandfound.entity.StatutSignalement;
import com.petconnect.lostandfound.entity.TypeSignalement;
import com.petconnect.lostandfound.security.JwtPrincipal;
import com.petconnect.lostandfound.service.SignalementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for lost-and-found report operations.
 *
 * <p>Public endpoints (GET) are open to anonymous users.
 * Write endpoints (POST, PUT, PATCH) require a valid JWT and extract the user
 * identity from {@link JwtPrincipal} – never from request data.
 */
@RestController
@RequestMapping("/api/signalements")
@RequiredArgsConstructor
@Tag(name = "Signalements", description = "Lost & Found report management")
public class SignalementController {

    private final SignalementService signalementService;

    // ── Create ────────────────────────────────────────────────────────────

    @PostMapping
    @Operation(summary = "Create a report", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<SignalementResponse> create(
            @Valid @RequestBody CreateSignalementRequest req,
            @AuthenticationPrincipal JwtPrincipal principal) {

        SignalementResponse response = signalementService.create(req, principal.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── List (with optional filters) ──────────────────────────────────────

    @GetMapping
    @Operation(summary = "List reports with optional filters and pagination")
    public ResponseEntity<Page<SignalementResponse>> list(
            @RequestParam(required = false) TypeSignalement    type,
            @RequestParam(required = false) String             espece,
            @RequestParam(required = false) StatutSignalement  statut,
            @RequestParam(required = false) String             keyword,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {

        SignalementFilterRequest filter = new SignalementFilterRequest();
        filter.setType(type);
        filter.setEspece(espece);
        filter.setStatut(statut);
        filter.setKeyword(keyword);

        PageRequest pageable = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "dateSignalement"));

        return ResponseEntity.ok(signalementService.findAll(filter, pageable));
    }

    // ── Get by ID ─────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    @Operation(summary = "Get a report by ID")
    public ResponseEntity<SignalementResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(signalementService.findById(id));
    }

    // ── Get my own reports ────────────────────────────────────────────────

    @GetMapping("/mes-signalements")
    @Operation(summary = "Get the authenticated user's own reports",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Page<SignalementResponse>> myReports(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {

        PageRequest pageable = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "dateSignalement"));
        return ResponseEntity.ok(signalementService.findByUser(principal.userId(), pageable));
    }

    // ── Update ────────────────────────────────────────────────────────────

    @PutMapping("/{id}")
    @Operation(summary = "Update a report", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<SignalementResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSignalementRequest req,
            @AuthenticationPrincipal JwtPrincipal principal) {

        return ResponseEntity.ok(signalementService.update(id, req, principal.userId()));
    }

    // ── Close ─────────────────────────────────────────────────────────────

    @PatchMapping("/{id}/close")
    @Operation(summary = "Close a report", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<SignalementResponse> close(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {

        return ResponseEntity.ok(signalementService.close(id, principal.userId()));
    }
}
