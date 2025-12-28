package com.microservices.netflix.auth.sso.domain.exception.auth;

import com.microservices.netflix.auth.sso.domain.exception.base.DomainException;

/**
 * Exception thrown when password update fails.
 */
public class UpdatePasswordException extends DomainException {

    private final String username;

    public UpdatePasswordException(String username, String message) {
        super(String.format("Couldn't update password for user [%s]: %s", username, message));
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
