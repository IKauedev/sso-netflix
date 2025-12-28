package com.microservices.netflix.auth.sso.application.service;

import com.microservices.netflix.auth.sso.application.dto.request.RegistrationRequest;
import com.microservices.netflix.auth.sso.application.port.in.EmailVerificationTokenUseCase;
import com.microservices.netflix.auth.sso.application.port.in.RegistrationUseCase;
import com.microservices.netflix.auth.sso.application.port.in.UserUseCase;
import com.microservices.netflix.auth.sso.domain.exception.resource.ResourceAlreadyInUseException;
import com.microservices.netflix.auth.sso.domain.exception.resource.ResourceNotFoundException;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.model.token.EmailVerificationToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Application Service for user registration use cases.
 */
@Service
@Transactional
public class RegistrationAppService implements RegistrationUseCase {

    private static final Logger logger = LoggerFactory.getLogger(RegistrationAppService.class);

    private final UserUseCase userService;
    private final EmailVerificationTokenUseCase emailVerificationTokenService;

    public RegistrationAppService(UserUseCase userService,
            EmailVerificationTokenUseCase emailVerificationTokenService) {
        this.userService = userService;
        this.emailVerificationTokenService = emailVerificationTokenService;
    }

    @Override
    public Optional<User> registerUser(RegistrationRequest newRegistrationRequest) {
        String email = newRegistrationRequest.getEmail();
        if (emailAlreadyExists(email)) {
            logger.error("Email already exists: {}", email);
            throw new ResourceAlreadyInUseException("Email", "Address", email);
        }
        logger.info("Trying to register new user [{}]", email);
        User newUser = userService.createUser(newRegistrationRequest);
        User registeredNewUser = userService.save(newUser);
        return Optional.ofNullable(registeredNewUser);
    }

    @Override
    public Boolean emailAlreadyExists(String email) {
        return userService.existsByEmail(email);
    }

    @Override
    public Boolean usernameAlreadyExists(String username) {
        return userService.existsByUsername(username);
    }

    @Override
    public Optional<User> confirmEmailRegistration(String emailToken) {
        EmailVerificationToken emailVerificationToken = emailVerificationTokenService.findByToken(emailToken)
                .orElseThrow(() -> new ResourceNotFoundException("Token", "Email verification", emailToken));

        User registeredUser = emailVerificationToken.getUser();
        if (registeredUser.getEmailVerified()) {
            logger.info("User [{}] already registered.", emailToken);
            return Optional.of(registeredUser);
        }

        emailVerificationTokenService.verifyExpiration(emailVerificationToken);
        emailVerificationToken.setConfirmedStatus();
        emailVerificationTokenService.save(emailVerificationToken);

        registeredUser.markVerificationConfirmed();
        userService.save(registeredUser);
        return Optional.of(registeredUser);
    }

    @Override
    public Optional<EmailVerificationToken> recreateRegistrationToken(String existingToken) {
        EmailVerificationToken emailVerificationToken = emailVerificationTokenService.findByToken(existingToken)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Token", "Existing email verification", existingToken));

        if (emailVerificationToken.getUser().getEmailVerified()) {
            return Optional.empty();
        }
        return Optional.ofNullable(
                emailVerificationTokenService.updateExistingTokenWithNameAndExpiry(emailVerificationToken));
    }
}




