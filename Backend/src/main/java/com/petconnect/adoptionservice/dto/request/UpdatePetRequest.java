package com.petconnect.adoptionservice.dto.request;

import com.petconnect.adoptionservice.entity.enums.PetGender;
import com.petconnect.adoptionservice.entity.enums.PetType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * All fields are optional — only non-null values are applied.
 */
@Getter
@Setter
public class UpdatePetRequest {

    @Size(max = 100)
    private String name;

    private PetType type;

    @Size(max = 100)
    private String breed;

    @Min(0)
    private Integer ageMonths;

    private PetGender gender;

    @Size(max = 1000)
    private String description;
}
