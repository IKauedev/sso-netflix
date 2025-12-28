package com.microservices.netflix.auth.sso.application.port.in;

import com.microservices.netflix.auth.sso.domain.model.token.EmailVerificationToken;
import com.microservices.netflix.auth.sso.domain.model.user.User;

import java.util.Optional;

/**
 * Input port for email verification token use cases
 */
public interface EmailVerificationTokenUseCase {

    /**
     * Create email verification token for user
     */
    void createVerificationToken(User user, String token);

    /**
     * Update existing verification token
     */
    EmailVerificationToken updateExistingTokenWithNameAndExpiry(EmailVerificationToken existingToken);

    /**
     * Find token by string value
     */
    Optional<EmailVerificationToken> findByToken(String token);

    /**
     * Generate new token value
     */
    String generateNewToken();

    /**
     * Verify token expiration
     */
    void verifyExpiration(EmailVerificationToken token);

    /**
     * Save token
     */
    EmailVerificationToken save(EmailVerificationToken token);
}




