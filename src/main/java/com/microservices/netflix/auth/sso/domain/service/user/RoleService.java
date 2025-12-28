package com.microservices.netflix.auth.sso.domain.service.user;

import com.microservices.netflix.auth.sso.application.port.in.RoleUseCase;
import com.microservices.netflix.auth.sso.domain.model.user.Role;
import com.microservices.netflix.auth.sso.domain.model.user.RoleName;
import com.microservices.netflix.auth.sso.domain.repository.IRoleRepository;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Optional;

@Service
public class RoleService implements RoleUseCase {

    private final IRoleRepository roleRepository;

    public RoleService(IRoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    /**
     * Find all roles from the database
     */
    @Override
    public Collection<Role> findAll() {
        return roleRepository.findAll();
    }

    /**
     * Find role by name
     */
    @Override
    public Optional<Role> findByName(RoleName roleName) {
        return roleRepository.findByRole(roleName);
    }
}
