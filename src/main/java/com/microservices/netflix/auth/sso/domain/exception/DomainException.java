package com.microservices.netflix.auth.sso.domain.exception;

/**
 * Base exception for all domain exceptions
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }

    protected DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
