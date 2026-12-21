package com.petconnect.lostandfound.exception;

/**
 * Thrown when a photo record is not found.  Maps to HTTP 404.
 */
public class PhotoNotFoundException extends RuntimeException {

    public PhotoNotFoundException(Long id) {
        super("Photo not found with id: " + id);
    }
}
