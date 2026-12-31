package com.notepersona.exception;

import org.springframework.http.HttpStatus;

/** Status 400: the request has wrong or missing data. */
public class BadRequestException extends ApiException {
    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
