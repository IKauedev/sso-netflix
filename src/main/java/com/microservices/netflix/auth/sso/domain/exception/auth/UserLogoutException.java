package com.microservices.netflix.auth.sso.domain.exception.auth;

import com.microservices.netflix.auth.sso.domain.exception.base.DomainException;

/**
 * Exception thrown when user logout fails.
 */
public class UserLogoutException extends DomainException {

    private final String username;
    private final String message;

    public UserLogoutException(String username, String message) {
        super(String.format("Couldn't log out device [%s] for user [%s]. %s", username, username, message));
        this.username = username;
        this.message = message;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
