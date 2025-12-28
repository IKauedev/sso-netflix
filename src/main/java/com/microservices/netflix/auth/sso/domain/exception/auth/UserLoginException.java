package com.microservices.netflix.auth.sso.domain.exception.auth;

import com.microservices.netflix.auth.sso.domain.exception.base.DomainException;

/**
 * Exception thrown when user login fails.
 */
public class UserLoginException extends DomainException {

    public UserLoginException(String message) {
        super(message);
    }
}
