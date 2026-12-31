package com.notepersona.exception;

import org.springframework.http.HttpStatus;

/** Used when Gemini fails or has no API key. The status is chosen where it is thrown. */
public class ExternalServiceException extends ApiException {
    public ExternalServiceException(HttpStatus status, String message) {
        super(status, message);
    }
}
