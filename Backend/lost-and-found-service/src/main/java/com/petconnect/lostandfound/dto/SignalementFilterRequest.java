package com.petconnect.lostandfound.dto;

import com.petconnect.lostandfound.entity.StatutSignalement;
import com.petconnect.lostandfound.entity.TypeSignalement;
import lombok.Data;

/**
 * Filter criteria passed as query parameters to the report listing endpoint.
 *
 * <p>All fields are optional.  When a field is null it is excluded from the
 * WHERE clause so that callers can apply only the filters they care about.
 */
@Data
public class SignalementFilterRequest {

    /** LOST or FOUND */
    private TypeSignalement type;

    /** Species keyword (case-insensitive partial match). */
    private String espece;

    /** OPEN or CLOSED */
    private StatutSignalement statut;

    /** Free-text search applied to nomAnimal and description. */
    private String keyword;
}
