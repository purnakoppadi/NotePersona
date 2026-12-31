package com.notepersona.exception;

import org.springframework.http.HttpStatus;

/** Status 401: wrong email, password or sync secret, or the user no longer exists. */
public class UnauthorizedException extends ApiException {
    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}
