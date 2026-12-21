package com.petconnect.adoptionservice.dto.response;

import com.petconnect.adoptionservice.entity.enums.PetGender;
import com.petconnect.adoptionservice.entity.enums.PetStatus;
import com.petconnect.adoptionservice.entity.enums.PetType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class PetResponse {

    private Long   id;
    private String name;
    private PetType  type;
    private String breed;
    private Integer ageMonths;
    private PetGender gender;
    private String description;

    /** Full URL to retrieve the pet's image, e.g. http://localhost:8083/api/pets/images/abc.jpg */
    private String imageUrl;

    private PetStatus status;
    private Long      shelterId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
