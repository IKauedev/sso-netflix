package com.microservices.netflix.auth.sso.domain.service.token;

import com.microservices.netflix.auth.sso.application.port.in.RefreshTokenUseCase;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;
import com.microservices.netflix.auth.sso.domain.repository.IRefreshTokenRepository;
import com.microservices.netflix.auth.sso.domain.exception.token.TokenRefreshException;
import com.microservices.netflix.auth.sso.domain.service.token.port.TokenDomainService;
import com.microservices.netflix.auth.sso.util.Util;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Application service for refresh token operations.
 * Coordinates between domain services and repositories.
 */
@Service
public class RefreshTokenService implements RefreshTokenUseCase {

    private final IRefreshTokenRepository refreshTokenRepository;
    private final TokenDomainService tokenDomainService;

    @Value("${app.token.refresh.duration}")
    private Long refreshTokenDurationMs;

    public RefreshTokenService(IRefreshTokenRepository refreshTokenRepository,
            TokenDomainService tokenDomainService) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenDomainService = tokenDomainService;
    }

    /**
     * Find a refresh token based on the natural id i.e the token itself.
     */
    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    /**
     * Persist the updated refreshToken instance to database.
     */
    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Creates and returns a new refresh token.
     * Uses TokenDomainService for token creation logic.
     */
    @Override
    public RefreshToken createRefreshToken() {
        String token = Util.generateRandomUuid();
        return tokenDomainService.createRefreshToken(token, refreshTokenDurationMs);
    }

    /**
     * Verify whether the token provided has expired.
     * Uses TokenDomainService for expiration logic.
     */
    @Override
    public void verifyExpiration(RefreshToken token) {
        if (tokenDomainService.isTokenExpired(token.getExpiryDate())) {
            throw new TokenRefreshException(token.getToken(), "Expired token. Please issue a new request");
        }
    }

    /**
     * Delete the refresh token associated with the user device.
     */
    @Override
    public void deleteById(Long id) {
        refreshTokenRepository.deleteById(id);
    }

    /**
     * Increase the count of the token usage in the database.
     * Useful for audit purposes.
     */
    @Override
    public void increaseCount(RefreshToken refreshToken) {
        refreshToken.incrementRefreshCount();
        save(refreshToken);
    }
}
