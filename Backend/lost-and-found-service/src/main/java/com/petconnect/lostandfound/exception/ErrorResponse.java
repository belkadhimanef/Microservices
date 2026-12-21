package com.petconnect.lostandfound.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Uniform error body returned by {@link GlobalExceptionHandler} for all
 * handled exceptions.
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private final int    status;
    private final String error;
    private final String message;
    private final LocalDateTime timestamp;

    /** Present only on validation errors – field name → rejection reason. */
    private final Map<String, String> fieldErrors;
}
