package com.microservices.netflix.auth.sso.domain.exception;

/**
 * Exception thrown when user login fails
 */
public class UserLoginException extends DomainException {

    public UserLoginException(String message) {
        super(message);
    }
}
