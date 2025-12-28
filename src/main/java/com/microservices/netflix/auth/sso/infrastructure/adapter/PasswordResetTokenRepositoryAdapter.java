package com.microservices.netflix.auth.sso.infrastructure.adapter;

import com.microservices.netflix.auth.sso.domain.repository.IPasswordResetTokenRepository;
import com.microservices.netflix.auth.sso.domain.model.token.PasswordResetToken;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.infrastructure.repository.PasswordResetTokenRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PasswordResetTokenRepositoryAdapter implements IPasswordResetTokenRepository {

    private final PasswordResetTokenRepository repository;

    public PasswordResetTokenRepositoryAdapter(PasswordResetTokenRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<PasswordResetToken> findByToken(String token) {
        return repository.findByToken(token);
    }

    @Override
    public List<PasswordResetToken> findActiveTokensForUser(User user) {
        return repository.findActiveTokensForUser(user);
    }

    @Override
    public PasswordResetToken save(PasswordResetToken token) {
        return repository.save(token);
    }
}




