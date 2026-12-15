package com.devconnect.DevConnect.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a request refers to something invalid, e.g. an unknown skill ID -> 400.
 * @ResponseStatus tells Spring which HTTP status to send when this
 * exception leaves a controller (no global handler needed for this lab).
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
