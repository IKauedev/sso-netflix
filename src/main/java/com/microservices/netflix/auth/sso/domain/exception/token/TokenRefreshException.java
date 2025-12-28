package com.microservices.netflix.auth.sso.domain.exception.token;

import com.microservices.netflix.auth.sso.domain.exception.base.DomainException;

/**
 * Exception thrown when token refresh fails.
 */
public class TokenRefreshException extends DomainException {

    private final String token;

    public TokenRefreshException(String token, String message) {
        super(String.format("Couldn't refresh token [%s]: %s", token, message));
        this.token = token;
    }

    public String getToken() {
        return token;
    }
}
