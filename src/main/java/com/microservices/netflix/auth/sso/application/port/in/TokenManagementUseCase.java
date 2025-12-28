package com.microservices.netflix.auth.sso.application.port.in;

import com.microservices.netflix.auth.sso.application.dto.request.TokenRefreshRequest;

import java.util.Optional;

/**
 * Input port for token management use cases
 */
public interface TokenManagementUseCase {

    /**
     * Refresh JWT token using refresh token
     */
    Optional<String> refreshJwtToken(TokenRefreshRequest tokenRefreshRequest);
}




