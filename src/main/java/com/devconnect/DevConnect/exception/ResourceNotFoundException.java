package com.devconnect.DevConnect.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a developer, project or skill ID does not exist -> 404.
 * @ResponseStatus tells Spring which HTTP status to send when this
 * exception leaves a controller (no global handler needed for this lab).
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
