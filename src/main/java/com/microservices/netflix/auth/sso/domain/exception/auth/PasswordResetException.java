package com.microservices.netflix.auth.sso.domain.exception.auth;

import com.microservices.netflix.auth.sso.domain.exception.base.DomainException;

/**
 * Exception thrown when password reset fails.
 */
public class PasswordResetException extends DomainException {

    private final String token;

    public PasswordResetException(String token, String message) {
        super(String.format("Couldn't reset password for token [%s]: %s", token, message));
        this.token = token;
    }

    public String getToken() {
        return token;
    }
}
