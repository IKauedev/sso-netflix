
package com.microservices.netflix.auth.sso.infrastructure.repository;

import com.microservices.netflix.auth.sso.domain.model.user.Role;
import com.microservices.netflix.auth.sso.domain.model.user.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByRole(RoleName role);
}




