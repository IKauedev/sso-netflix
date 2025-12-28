package com.microservices.netflix.auth.sso.domain.model.token;

/**
 * Enum representing the status of a verification token.
 */
public enum TokenStatus {

    /**
     * Token is in pending state awaiting user confirmation
     */
    STATUS_PENDING,

    /**
     * Token has been confirmed successfully by the user
     */
    STATUS_CONFIRMED
}
