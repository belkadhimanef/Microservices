package com.petconnect.lostandfound.service;

import com.petconnect.lostandfound.dto.*;
import com.petconnect.lostandfound.entity.Localisation;
import com.petconnect.lostandfound.entity.Photo;
import com.petconnect.lostandfound.entity.Signalement;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Converts between JPA entities and DTOs.
 *
 * <p>Kept as a plain Spring component (no MapStruct) to avoid an extra
 * annotation-processor dependency and keep the build simple.
 */
@Component
public class SignalementMapper {

    public SignalementResponse toResponse(Signalement s) {
        return SignalementResponse.builder()
                .id(s.getId())
                .utilisateurId(s.getUtilisateurId())
                .nomAnimal(s.getNomAnimal())
                .espece(s.getEspece())
                .description(s.getDescription())
                .type(s.getType())
                .dateSignalement(s.getDateSignalement())
                .statut(s.getStatut())
                .contact(s.getContact())
                .localisation(toLocalisationResponse(s.getLocalisation()))
                .photos(toPhotoResponseList(s.getPhotos()))
                .build();
    }

    public LocalisationResponse toLocalisationResponse(Localisation l) {
        if (l == null) return null;
        return LocalisationResponse.builder()
                .id(l.getId())
                .adresse(l.getAdresse())
                .latitude(l.getLatitude())
                .longitude(l.getLongitude())
                .build();
    }

    public List<PhotoResponse> toPhotoResponseList(List<Photo> photos) {
        if (photos == null) return List.of();
        return photos.stream().map(this::toPhotoResponse).toList();
    }

    public PhotoResponse toPhotoResponse(Photo p) {
        return PhotoResponse.builder()
                .id(p.getId())
                .url(p.getUrl())
                .dateAjout(p.getDateAjout())
                .build();
    }

    public Localisation toLocalisation(LocalisationRequest req) {
        if (req == null) return null;
        return Localisation.builder()
                .adresse(req.getAdresse())
                .latitude(req.getLatitude())
                .longitude(req.getLongitude())
                .build();
    }
}
