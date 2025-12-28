package com.microservices.netflix.auth.sso.application.port.in;

import com.microservices.netflix.auth.sso.application.dto.request.PasswordResetLinkRequest;
import com.microservices.netflix.auth.sso.application.dto.request.PasswordResetRequest;
import com.microservices.netflix.auth.sso.application.dto.request.UpdatePasswordRequest;
import com.microservices.netflix.auth.sso.domain.model.user.CustomUserDetails;
import com.microservices.netflix.auth.sso.domain.model.token.PasswordResetToken;
import com.microservices.netflix.auth.sso.domain.model.user.User;

import java.util.Optional;

/**
 * Input port for password management use cases
 */
public interface PasswordManagementUseCase {

    /**
     * Generate password reset token
     */
    Optional<PasswordResetToken> generatePasswordResetToken(PasswordResetLinkRequest request);

    /**
     * Reset password using token
     */
    Optional<User> resetPassword(PasswordResetRequest request);

    /**
     * Update password for logged in user
     */
    Optional<User> updatePassword(CustomUserDetails customUserDetails, UpdatePasswordRequest updatePasswordRequest);
}




