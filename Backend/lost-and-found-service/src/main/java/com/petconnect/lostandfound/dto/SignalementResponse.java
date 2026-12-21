package com.petconnect.lostandfound.dto;

import com.petconnect.lostandfound.entity.StatutSignalement;
import com.petconnect.lostandfound.entity.TypeSignalement;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Full report representation returned by the API.
 */
@Data
@Builder
public class SignalementResponse {

    private Long                utilisateurId;
    private Long                id;
    private String              nomAnimal;
    private String              espece;
    private String              description;
    private TypeSignalement     type;
    private LocalDateTime       dateSignalement;
    private StatutSignalement   statut;
    private String              contact;
    private LocalisationResponse localisation;
    private List<PhotoResponse> photos;
}
