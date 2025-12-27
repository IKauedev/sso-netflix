package com.microservices.netflix.auth.sso.domain.service.impl;

import com.microservices.netflix.auth.sso.domain.model.Role;
import com.microservices.netflix.auth.sso.domain.model.User;
import com.microservices.netflix.auth.sso.domain.service.port.UserDomainService;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * Domain service implementation for user-related business logic.
 * Contains pure domain logic without infrastructure concerns.
 */
@Service
public class UserDomainServiceImpl implements UserDomainService {

    @Override
    public User createUser(String email, String username, String encodedPassword, Set<Role> roles) {
        User user = new User();
        user.setEmail(email);
        user.setUsername(username);
        user.setPassword(encodedPassword);
        user.addRoles(roles);
        user.setActive(true);
        user.setEmailVerified(false);
        return user;
    }

    @Override
    public void markEmailVerified(User user) {
        user.markVerificationConfirmed();
    }

    @Override
    public void updatePassword(User user, String encodedPassword) {
        user.setPassword(encodedPassword);
    }

    @Override
    public boolean canActivate(User user) {
        return user.getEmailVerified() && user.getActive();
    }
}
