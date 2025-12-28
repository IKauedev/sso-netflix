package com.microservices.netflix.auth.sso.infrastructure.adapter;

import com.microservices.netflix.auth.sso.domain.repository.IRefreshTokenRepository;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;
import com.microservices.netflix.auth.sso.infrastructure.repository.RefreshTokenRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RefreshTokenRepositoryAdapter implements IRefreshTokenRepository {

    private final RefreshTokenRepository repository;

    public RefreshTokenRepositoryAdapter(RefreshTokenRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<RefreshToken> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return repository.findByToken(token);
    }

    @Override
    public RefreshToken save(RefreshToken token) {
        return repository.save(token);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}




