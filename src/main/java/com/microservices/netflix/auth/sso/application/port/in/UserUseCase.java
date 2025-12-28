package com.microservices.netflix.auth.sso.application.port.in;

import com.microservices.netflix.auth.sso.application.dto.request.LogOutRequest;
import com.microservices.netflix.auth.sso.application.dto.request.RegistrationRequest;
import com.microservices.netflix.auth.sso.domain.model.user.CustomUserDetails;
import com.microservices.netflix.auth.sso.domain.model.user.User;

import java.util.Optional;

/**
 * Input port for user management use cases
 */
public interface UserUseCase {

    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by id
     */
    Optional<User> findById(Long id);

    /**
     * Check if email exists
     */
    Boolean existsByEmail(String email);

    /**
     * Check if username exists
     */
    Boolean existsByUsername(String username);

    /**
     * Save user
     */
    User save(User user);

    /**
     * Create new user from registration request
     */
    User createUser(RegistrationRequest registerRequest);

    /**
     * Logout user from device
     */
    void logoutUser(CustomUserDetails currentUser, LogOutRequest logOutRequest);
}




