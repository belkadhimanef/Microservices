package com.petconnect.adoptionservice.mapper;

import com.petconnect.adoptionservice.dto.response.PetResponse;
import com.petconnect.adoptionservice.entity.Pet;
import org.springframework.stereotype.Component;

/**
 * Maps Pet entities to PetResponse DTOs.
 * The imageUrl is constructed from the imagePath stored on the entity.
 */
@Component
public class PetMapper {

    /**
     * @param baseUrl  e.g. "http://localhost:8083"  — used to build the full image URL.
     */
    public PetResponse toResponse(Pet pet, String baseUrl) {
        String imageUrl = null;
        if (pet.getImagePath() != null && !pet.getImagePath().isBlank()) {
            // Extract just the filename from the stored path
            String filename = java.nio.file.Paths.get(pet.getImagePath()).getFileName().toString();
            imageUrl = baseUrl + "/api/pets/images/" + filename;
        }

        return PetResponse.builder()
                .id(pet.getId())
                .name(pet.getName())
                .type(pet.getType())
                .breed(pet.getBreed())
                .ageMonths(pet.getAgeMonths())
                .gender(pet.getGender())
                .description(pet.getDescription())
                .imageUrl(imageUrl)
                .status(pet.getStatus())
                .shelterId(pet.getShelterId())
                .createdAt(pet.getCreatedAt())
                .updatedAt(pet.getUpdatedAt())
                .build();
    }
}
