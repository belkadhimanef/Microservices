package com.petconnect.adoptionservice.dto.response;

import com.petconnect.adoptionservice.entity.enums.AdoptionStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AdoptionRequestResponse {

    private Long   id;
    private Long   petId;
    private String petName;
    private Long   applicantId;
    private String message;
    private AdoptionStatus status;
    private LocalDateTime  createdAt;
    private LocalDateTime  updatedAt;
}
