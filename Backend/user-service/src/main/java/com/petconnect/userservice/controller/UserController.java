package com.petconnect.userservice.controller;

import com.petconnect.userservice.dto.UpdateProfileRequest;
import com.petconnect.userservice.dto.UserResponse;
import com.petconnect.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "Own-profile operations for authenticated users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    /**
     * Returns the profile of the currently authenticated user.
     * Identity comes from the validated JWT — no user-supplied ID is trusted.
     */
    @GetMapping("/me")
    @Operation(
        summary = "Get own profile",
        responses = {
            @ApiResponse(responseCode = "200", description = "Profile returned"),
            @ApiResponse(responseCode = "401", description = "Not authenticated")
        }
    )
    public UserResponse getMe(@AuthenticationPrincipal UserDetails principal) {
        return userService.getCurrentUser(principal);
    }

    @PutMapping("/me")
    @Operation(
        summary = "Update own profile",
        description = "Updates firstName, lastName, phone and/or address. Role and email cannot be changed here.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Profile updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Not authenticated")
        }
    )
    public UserResponse updateMe(@AuthenticationPrincipal UserDetails principal,
                                 @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateCurrentUser(principal, request);
    }

    /**
     * Any authenticated user can look up another user by ID.
     * Extend with {@code @PreAuthorize} if you want to restrict this further.
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Get user by ID",
        responses = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "401", description = "Not authenticated")
        }
    )
    public UserResponse getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
}
