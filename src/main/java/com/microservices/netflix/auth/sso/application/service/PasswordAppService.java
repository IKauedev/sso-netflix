package com.microservices.netflix.auth.sso.application.service;

import com.microservices.netflix.auth.sso.application.dto.request.PasswordResetLinkRequest;
import com.microservices.netflix.auth.sso.application.dto.request.PasswordResetRequest;
import com.microservices.netflix.auth.sso.application.dto.request.UpdatePasswordRequest;
import com.microservices.netflix.auth.sso.application.port.in.PasswordManagementUseCase;
import com.microservices.netflix.auth.sso.application.port.in.PasswordResetTokenUseCase;
import com.microservices.netflix.auth.sso.application.port.in.UserUseCase;
import com.microservices.netflix.auth.sso.application.port.out.PasswordEncoderPort;
import com.microservices.netflix.auth.sso.domain.exception.auth.PasswordResetLinkException;
import com.microservices.netflix.auth.sso.domain.exception.auth.UpdatePasswordException;
import com.microservices.netflix.auth.sso.domain.model.user.CustomUserDetails;
import com.microservices.netflix.auth.sso.domain.model.token.PasswordResetToken;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Application Service for password management use cases.
 */
@Service
@Transactional
public class PasswordAppService implements PasswordManagementUseCase {

    private static final Logger logger = LoggerFactory.getLogger(PasswordAppService.class);

    private final UserUseCase userService;
    private final PasswordEncoderPort passwordEncoder;
    private final PasswordResetTokenUseCase passwordResetService;

    public PasswordAppService(UserUseCase userService,
            PasswordEncoderPort passwordEncoder,
            PasswordResetTokenUseCase passwordResetService) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.passwordResetService = passwordResetService;
    }

    @Override
    public Optional<PasswordResetToken> generatePasswordResetToken(PasswordResetLinkRequest passwordResetLinkRequest) {
        String email = passwordResetLinkRequest.getEmail();
        logger.info("Generating password reset token for email: {}", email);
        return userService.findByEmail(email)
                .map(passwordResetService::createToken)
                .orElseThrow(() -> new PasswordResetLinkException(email,
                        "No matching user found for the given request"));
    }

    @Override
    public Optional<User> resetPassword(PasswordResetRequest request) {
        PasswordResetToken token = passwordResetService.getValidToken(request);
        final String encodedPassword = passwordEncoder.encode(request.getConfirmPassword());

        return Optional.of(token)
                .map(passwordResetService::claimToken)
                .map(PasswordResetToken::getUser)
                .map(user -> {
                    user.setPassword(encodedPassword);
                    userService.save(user);
                    logger.info("Password reset successful for user: {}", user.getEmail());
                    return user;
                });
    }

    @Override
    public Optional<User> updatePassword(CustomUserDetails customUserDetails,
            UpdatePasswordRequest updatePasswordRequest) {
        String email = customUserDetails.getEmail();
        User currentUser = userService.findByEmail(email)
                .orElseThrow(() -> new UpdatePasswordException(email, "No matching user found"));

        if (!currentPasswordMatches(currentUser, updatePasswordRequest.getOldPassword())) {
            logger.warn("Invalid current password for user [{}]", email);
            throw new UpdatePasswordException(currentUser.getEmail(), "Invalid current password");
        }

        String newPassword = passwordEncoder.encode(updatePasswordRequest.getNewPassword());
        currentUser.setPassword(newPassword);
        userService.save(currentUser);
        logger.info("Password updated successfully for user: {}", email);
        return Optional.of(currentUser);
    }

    private Boolean currentPasswordMatches(User currentUser, String password) {
        return passwordEncoder.matches(password, currentUser.getPassword());
    }
}




