package com.petconnect.lostandfound.exception;

/**
 * Thrown when the authenticated user tries to modify a resource they do not
 * own.  Maps to HTTP 403.
 */
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException() {
        super("You are not allowed to modify this resource");
    }
}
