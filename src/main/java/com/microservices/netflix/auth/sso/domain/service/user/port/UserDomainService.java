package com.microservices.netflix.auth.sso.domain.service.user.port;

import com.microservices.netflix.auth.sso.domain.model.user.Role;
import com.microservices.netflix.auth.sso.domain.model.user.User;

import java.util.Set;

/**
 * Domain service interface for user-related business logic.
 * Contains pure domain logic without infrastructure concerns.
 */
public interface UserDomainService {

    /**
     * Creates a new user with the given attributes.
     * This is pure domain logic for user creation.
     */
    User createUser(String email, String username, String encodedPassword, Set<Role> roles);

    /**
     * Marks a user's email as verified.
     */
    void markEmailVerified(User user);

    /**
     * Updates a user's password.
     */
    void updatePassword(User user, String encodedPassword);

    /**
     * Validates if a user can be activated.
     */
    boolean canActivate(User user);
}
