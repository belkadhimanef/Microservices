package com.petconnect.lostandfound.dto;

import com.petconnect.lostandfound.entity.TypeSignalement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Payload for creating a new report.
 *
 * <p>{@code utilisateurId} is intentionally absent – it is always taken from
 * the validated JWT, never from the request body.
 */
@Data
public class CreateSignalementRequest {

    @NotBlank(message = "Animal name is required")
    private String nomAnimal;

    @NotBlank(message = "Species is required")
    private String espece;

    private String description;

    @NotNull(message = "Type is required (LOST or FOUND)")
    private TypeSignalement type;

    private String contact;

    @NotNull(message = "Location is required")
    @Valid
    private LocalisationRequest localisation;
}
