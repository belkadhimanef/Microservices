package com.petconnect.adoptionservice.mapper;

import com.petconnect.adoptionservice.dto.response.AdoptionRequestResponse;
import com.petconnect.adoptionservice.entity.AdoptionRequest;
import org.springframework.stereotype.Component;

@Component
public class AdoptionRequestMapper {

    public AdoptionRequestResponse toResponse(AdoptionRequest request) {
        return AdoptionRequestResponse.builder()
                .id(request.getId())
                .petId(request.getPet().getId())
                .petName(request.getPet().getName())
                .applicantId(request.getApplicantId())
                .message(request.getMessage())
                .status(request.getStatus())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }
}
