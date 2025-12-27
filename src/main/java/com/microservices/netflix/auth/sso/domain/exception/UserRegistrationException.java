package com.microservices.netflix.auth.sso.domain.exception;

/**
 * Exception thrown when user registration fails
 */
public class UserRegistrationException extends DomainException {

    private final String email;

    public UserRegistrationException(String email, String message) {
        super(String.format("Failed to register user [%s]: %s", email, message));
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
