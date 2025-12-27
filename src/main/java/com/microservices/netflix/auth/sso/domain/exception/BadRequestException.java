package com.microservices.netflix.auth.sso.domain.exception;

/**
 * Exception thrown when a bad request is made
 */
public class BadRequestException extends DomainException {

    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
