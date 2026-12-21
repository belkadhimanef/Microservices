package com.petconnect.lostandfound.exception;

/**
 * Thrown when an uploaded file has an unsupported content type or exceeds the
 * size limit.  Maps to HTTP 400.
 */
public class InvalidFileException extends RuntimeException {

    public InvalidFileException(String message) {
        super(message);
    }
}
