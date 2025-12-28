package com.microservices.netflix.auth.sso.application.port.in;

import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;

import java.util.Optional;

/**
 * Input port for refresh token use cases
 */
public interface RefreshTokenUseCase {

    /**
     * Find refresh token by natural id (token string)
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Save refresh token
     */
    RefreshToken save(RefreshToken refreshToken);

    /**
     * Create new refresh token
     */
    RefreshToken createRefreshToken();

    /**
     * Verify token expiration
     */
    void verifyExpiration(RefreshToken token);

    /**
     * Delete refresh token by id
     */
    void deleteById(Long id);

    /**
     * Increase refresh count
     */
    void increaseCount(RefreshToken refreshToken);
}




