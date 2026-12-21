package com.petconnect.adoptionservice.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAdoptionRequest {

    @NotNull(message = "Pet ID is required")
    private Long petId;

    @Size(max = 500, message = "Message must be 500 characters or fewer")
    private String message;
}
