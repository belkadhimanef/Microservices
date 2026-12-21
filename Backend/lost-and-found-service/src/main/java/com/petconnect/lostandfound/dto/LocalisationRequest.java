package com.petconnect.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Payload for creating or updating a report's location.
 */
@Data
public class LocalisationRequest {

    @NotBlank(message = "Address is required")
    private String adresse;

    private Double latitude;
    private Double longitude;
}
