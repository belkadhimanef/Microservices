package com.petconnect.userservice.dto;

import com.petconnect.userservice.entity.Role;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 100)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    @Size(max = 150)
    private String email;

    /**
     * Password rules: minimum 8 characters, at least one uppercase letter,
     * one lowercase letter, one digit, and one special character.
     */
    @NotBlank(message = "Password is required")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&_#^])[A-Za-z\\d@$!%*?&_#^]{8,}$",
        message = "Password must be at least 8 characters and contain uppercase, lowercase, digit and special character"
    )
    private String password;

    @Size(max = 30)
    private String phone;

    @Size(max = 255)
    private String address;

    /**
     * Optional role chosen at registration.
     * Allowed values: USER, SHELTER, VETERINARIAN.
     * ADMIN cannot be self-assigned — defaults to USER if not provided.
     */
    private Role role;
}
