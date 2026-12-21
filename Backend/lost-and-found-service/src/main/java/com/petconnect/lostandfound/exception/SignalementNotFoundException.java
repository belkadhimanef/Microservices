package com.petconnect.lostandfound.exception;

/**
 * Thrown when a report is not found by ID.  Maps to HTTP 404.
 */
public class SignalementNotFoundException extends RuntimeException {

    public SignalementNotFoundException(Long id) {
        super("Signalement not found with id: " + id);
    }
}
