package com.microservices.netflix.auth.sso.domain.repository;

import com.microservices.netflix.auth.sso.domain.model.user.Role;
import com.microservices.netflix.auth.sso.domain.model.user.RoleName;

import java.util.Collection;
import java.util.Optional;

public interface IRoleRepository {
    Collection<Role> findAll();

    Optional<Role> findByRole(RoleName roleName);
}




