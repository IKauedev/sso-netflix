package com.microservices.netflix.auth.sso.domain.exception.base;

/**
 * Exception thrown when a bad request is made.
 * Used for general invalid request scenarios.
 */
public class BadRequestException extends DomainException {

    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
