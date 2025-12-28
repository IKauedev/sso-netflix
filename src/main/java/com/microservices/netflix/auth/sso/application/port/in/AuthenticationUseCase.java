package com.microservices.netflix.auth.sso.application.port.in;

import com.microservices.netflix.auth.sso.application.dto.request.LoginRequest;
import com.microservices.netflix.auth.sso.domain.model.user.CustomUserDetails;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

/**
 * Input port for authentication use cases
 */
public interface AuthenticationUseCase {

    /**
     * Authenticate user with credentials
     */
    Optional<Authentication> authenticateUser(LoginRequest loginRequest);

    /**
     * Generate JWT token for authenticated user
     */
    String generateToken(CustomUserDetails customUserDetails);

    /**
     * Create and persist refresh token for device
     */
    Optional<RefreshToken> createAndPersistRefreshTokenForDevice(Authentication authentication,
            LoginRequest loginRequest);
}




