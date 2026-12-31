package com.notepersona.exception;

import org.springframework.http.HttpStatus;

/** Status 404: the note or the user was not found. */
public class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
