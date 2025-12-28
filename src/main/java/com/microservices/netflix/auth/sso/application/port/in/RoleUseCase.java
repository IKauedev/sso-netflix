package com.microservices.netflix.auth.sso.application.port.in;

import com.microservices.netflix.auth.sso.domain.model.user.Role;
import com.microservices.netflix.auth.sso.domain.model.user.RoleName;

import java.util.Collection;
import java.util.Optional;

/**
 * Input port for role management use cases
 */
public interface RoleUseCase {

    /**
     * Find all roles
     */
    Collection<Role> findAll();

    /**
     * Find role by name
     */
    Optional<Role> findByName(RoleName roleName);
}




