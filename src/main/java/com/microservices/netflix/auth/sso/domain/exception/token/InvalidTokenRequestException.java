package com.microservices.netflix.auth.sso.domain.exception.token;

import com.microservices.netflix.auth.sso.domain.exception.base.DomainException;

/**
 * Exception thrown when a token request is invalid.
 */
public class InvalidTokenRequestException extends DomainException {

    private final String tokenType;
    private final String token;

    public InvalidTokenRequestException(String tokenType, String token, String message) {
        super(String.format("%s: [%s] token: [%s] ", message, tokenType, token));
        this.tokenType = tokenType;
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getToken() {
        return token;
    }
}
