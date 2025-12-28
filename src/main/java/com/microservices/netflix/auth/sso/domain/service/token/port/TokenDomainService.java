package com.microservices.netflix.auth.sso.domain.service.token.port;

import com.microservices.netflix.auth.sso.domain.model.token.PasswordResetToken;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.model.token.EmailVerificationToken;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;

/**
 * Domain service interface for token-related business logic.
 * Contains pure domain logic for token validation and creation.
 */
public interface TokenDomainService {

    /**
     * Creates a new email verification token for a user.
     */
    EmailVerificationToken createEmailVerificationToken(User user, String token, long expirationMillis);

    /**
     * Creates a new refresh token.
     */
    RefreshToken createRefreshToken(String token, long expirationMillis);

    /**
     * Creates a new password reset token for a user.
     */
    PasswordResetToken createPasswordResetToken(User user, String token, long expirationMillis);

    /**
     * Validates if a token has expired.
     */
    boolean isTokenExpired(java.time.Instant expiryDate);

    /**
     * Marks an email verification token as confirmed.
     */
    void confirmEmailVerificationToken(EmailVerificationToken token);

    /**
     * Claims a password reset token (marks it as used).
     */
    void claimPasswordResetToken(PasswordResetToken token);
}
