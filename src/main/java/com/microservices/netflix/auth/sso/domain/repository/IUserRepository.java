package com.microservices.netflix.auth.sso.domain.repository;

import com.microservices.netflix.auth.sso.domain.model.user.User;
import java.util.Optional;
import java.util.Collection;

public interface IUserRepository {
    Optional<User> findByUsername(String username);
    Boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
    Boolean existsByUsername(String username);
    Optional<User> findById(Long id);
    User save(User user);
    Collection<User> findAll();
}




