package com.petconnect.userservice.controller;

import com.petconnect.userservice.dto.AuthResponse;
import com.petconnect.userservice.dto.LoginRequest;
import com.petconnect.userservice.dto.RegisterRequest;
import com.petconnect.userservice.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Registration and login endpoints")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements   // no token needed
    @Operation(
        summary = "Register a new user",
        description = "Creates a USER-role account. ADMIN/privileged roles cannot be self-assigned.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Registered successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error",    content = @Content),
            @ApiResponse(responseCode = "409", description = "Email already exists", content = @Content)
        }
    )
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @SecurityRequirements   // no token needed
    @Operation(
        summary = "Authenticate a user",
        description = "Returns a JWT on success. Disabled accounts are rejected.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials", content = @Content),
            @ApiResponse(responseCode = "403", description = "Account disabled",    content = @Content)
        }
    )
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
