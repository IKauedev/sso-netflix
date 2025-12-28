package com.microservices.netflix.auth.sso.domain.exception.auth;

import com.microservices.netflix.auth.sso.domain.exception.base.DomainException;

/**
 * Exception thrown when password reset link generation fails.
 */
public class PasswordResetLinkException extends DomainException {

    private final String email;

    public PasswordResetLinkException(String email, String message) {
        super(String.format("Couldn't generate password reset link for email [%s]: %s", email, message));
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
