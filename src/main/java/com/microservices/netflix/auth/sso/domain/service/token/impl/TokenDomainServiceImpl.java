package com.microservices.netflix.auth.sso.domain.service.token.impl;

import com.microservices.netflix.auth.sso.domain.model.token.PasswordResetToken;
import com.microservices.netflix.auth.sso.domain.model.token.TokenStatus;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.model.token.EmailVerificationToken;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;
import com.microservices.netflix.auth.sso.domain.service.token.port.TokenDomainService;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Domain service implementation for token-related business logic.
 * Contains pure domain logic for token validation and creation.
 */
@Service
public class TokenDomainServiceImpl implements TokenDomainService {

    @Override
    public EmailVerificationToken createEmailVerificationToken(User user, String token, long expirationMillis) {
        EmailVerificationToken emailToken = new EmailVerificationToken();
        emailToken.setToken(token);
        emailToken.setUser(user);
        emailToken.setTokenStatus(TokenStatus.STATUS_PENDING);
        emailToken.setExpiryDate(Instant.now().plusMillis(expirationMillis));
        return emailToken;
    }

    @Override
    public RefreshToken createRefreshToken(String token, long expirationMillis) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(token);
        refreshToken.setExpiryDate(Instant.now().plusMillis(expirationMillis));
        refreshToken.setRefreshCount(0L);
        return refreshToken;
    }

    @Override
    public PasswordResetToken createPasswordResetToken(User user, String token, long expirationMillis) {
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(Instant.now().plusMillis(expirationMillis));
        resetToken.setClaimed(false);
        resetToken.setActive(true);
        return resetToken;
    }

    @Override
    public boolean isTokenExpired(Instant expiryDate) {
        return expiryDate.isBefore(Instant.now());
    }

    @Override
    public void confirmEmailVerificationToken(EmailVerificationToken token) {
        token.setConfirmedStatus();
    }

    @Override
    public void claimPasswordResetToken(PasswordResetToken token) {
        token.setClaimed(true);
    }
}
