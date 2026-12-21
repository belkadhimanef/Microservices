package com.petconnect.lostandfound.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Photo metadata returned to the client.  The actual binary is served by the
 * static resource handler at the given URL.
 */
@Data
@Builder
public class PhotoResponse {

    private Long          id;
    private String        url;
    private LocalDateTime dateAjout;
}
