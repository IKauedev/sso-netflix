package com.microservices.netflix.auth.sso.application.port.in;

import com.microservices.netflix.auth.sso.application.dto.request.RegistrationRequest;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.model.token.EmailVerificationToken;

import java.util.Optional;

/**
 * Input port for user registration use cases
 */
public interface RegistrationUseCase {

    /**
     * Register a new user
     */
    Optional<User> registerUser(RegistrationRequest registrationRequest);

    /**
     * Check if email already exists
     */
    Boolean emailAlreadyExists(String email);

    /**
     * Check if username already exists
     */
    Boolean usernameAlreadyExists(String username);

    /**
     * Confirm email registration with token
     */
    Optional<User> confirmEmailRegistration(String emailToken);

    /**
     * Recreate registration token for re-verification
     */
    Optional<EmailVerificationToken> recreateRegistrationToken(String existingToken);
}




