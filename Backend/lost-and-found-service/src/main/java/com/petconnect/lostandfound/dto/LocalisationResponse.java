package com.petconnect.lostandfound.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Read-only location data returned in report responses.
 */
@Data
@Builder
public class LocalisationResponse {

    private Long   id;
    private String adresse;
    private Double latitude;
    private Double longitude;
}
