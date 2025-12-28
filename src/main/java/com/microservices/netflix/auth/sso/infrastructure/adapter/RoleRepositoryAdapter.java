package com.microservices.netflix.auth.sso.infrastructure.adapter;

import com.microservices.netflix.auth.sso.domain.model.user.Role;
import com.microservices.netflix.auth.sso.domain.model.user.RoleName;
import com.microservices.netflix.auth.sso.domain.repository.IRoleRepository;
import com.microservices.netflix.auth.sso.infrastructure.repository.RoleRepository;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Optional;

@Component
public class RoleRepositoryAdapter implements IRoleRepository {

    private final RoleRepository roleRepository;

    public RoleRepositoryAdapter(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public Collection<Role> findAll() {
        return roleRepository.findAll();
    }

    @Override
    public Optional<Role> findByRole(RoleName roleName) {
        return roleRepository.findByRole(roleName);
    }
}




