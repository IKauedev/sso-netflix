package com.microservices.netflix.auth.sso.application.port.in;

import com.microservices.netflix.auth.sso.application.dto.request.PasswordResetRequest;
import com.microservices.netflix.auth.sso.domain.model.token.PasswordResetToken;
import com.microservices.netflix.auth.sso.domain.model.user.User;

import java.util.Optional;

/**
 * Input port for password reset token use cases
 */
public interface PasswordResetTokenUseCase {

    /**
     * Create password reset token for user
     */
    Optional<PasswordResetToken> createToken(User user);

    /**
     * Claim (use) the token
     */
    PasswordResetToken claimToken(PasswordResetToken token);

    /**
     * Get valid token from password reset request
     */
    PasswordResetToken getValidToken(PasswordResetRequest request);
}




