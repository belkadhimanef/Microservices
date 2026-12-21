package com.petconnect.userservice.controller;

import com.petconnect.userservice.dto.ChangeRoleRequest;
import com.petconnect.userservice.dto.ChangeStatusRequest;
import com.petconnect.userservice.dto.UserResponse;
import com.petconnect.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * All endpoints under /api/admin/** require ADMIN role.
 * That rule is enforced at the SecurityFilterChain level AND with
 * @PreAuthorize for defense-in-depth.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin – User Management", description = "Administrative operations (ADMIN role required)")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    @Operation(
        summary = "List all users",
        responses = {
            @ApiResponse(responseCode = "200", description = "User list returned"),
            @ApiResponse(responseCode = "403", description = "Not an admin")
        }
    )
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @PatchMapping("/users/{id}/role")
    @Operation(
        summary = "Change a user's role",
        responses = {
            @ApiResponse(responseCode = "200", description = "Role updated"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "403", description = "Not an admin")
        }
    )
    public UserResponse changeRole(@PathVariable Long id,
                                   @Valid @RequestBody ChangeRoleRequest request) {
        return userService.changeRole(id, request);
    }

    @PatchMapping("/users/{id}/status")
    @Operation(
        summary = "Enable or disable a user account",
        responses = {
            @ApiResponse(responseCode = "200", description = "Status updated"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "403", description = "Not an admin")
        }
    )
    public UserResponse changeStatus(@PathVariable Long id,
                                     @Valid @RequestBody ChangeStatusRequest request) {
        return userService.changeStatus(id, request);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
        summary = "Delete a user",
        responses = {
            @ApiResponse(responseCode = "204", description = "Deleted"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "403", description = "Not an admin")
        }
    )
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}
