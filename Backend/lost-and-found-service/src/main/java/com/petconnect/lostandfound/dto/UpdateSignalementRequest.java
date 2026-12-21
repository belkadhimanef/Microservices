package com.petconnect.lostandfound.dto;

import com.petconnect.lostandfound.entity.TypeSignalement;
import jakarta.validation.Valid;
import lombok.Data;

/**
 * Payload for updating an existing report.  All fields are optional so the
 * client can send only the fields it wants to change.
 */
@Data
public class UpdateSignalementRequest {

    private String nomAnimal;
    private String espece;
    private String description;
    private TypeSignalement type;
    private String contact;

    @Valid
    private LocalisationRequest localisation;
}
