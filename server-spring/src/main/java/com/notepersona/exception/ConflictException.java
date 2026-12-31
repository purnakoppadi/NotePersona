package com.notepersona.exception;

import org.springframework.http.HttpStatus;

/** Status 409: the data already exists, for example the email is already used. */
public class ConflictException extends ApiException {
    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
