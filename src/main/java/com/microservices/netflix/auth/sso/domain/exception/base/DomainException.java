package com.microservices.netflix.auth.sso.domain.exception.base;

/**
 * Base exception for all domain exceptions.
 * All custom exceptions in the domain layer should extend this class.
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }

    protected DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
