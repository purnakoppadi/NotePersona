package com.notepersona.exception;

import org.springframework.http.HttpStatus;

/** Parent of all our exceptions. It holds the HTTP status that we send back. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
