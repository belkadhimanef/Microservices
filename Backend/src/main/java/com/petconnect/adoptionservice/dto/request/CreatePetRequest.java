package com.petconnect.adoptionservice.dto.request;

import com.petconnect.adoptionservice.entity.enums.PetGender;
import com.petconnect.adoptionservice.entity.enums.PetType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreatePetRequest {

    @NotBlank(message = "Pet name is required")
    @Size(max = 100)
    private String name;

    @NotNull(message = "Pet type is required")
    private PetType type;

    @Size(max = 100)
    private String breed;

    @Min(value = 0, message = "Age in months must be 0 or greater")
    private Integer ageMonths;

    @NotNull(message = "Gender is required")
    private PetGender gender;

    @Size(max = 1000, message = "Description must be 1000 characters or fewer")
    private String description;
}
