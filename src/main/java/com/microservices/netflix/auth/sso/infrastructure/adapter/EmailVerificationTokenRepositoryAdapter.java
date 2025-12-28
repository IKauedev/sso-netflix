package com.microservices.netflix.auth.sso.infrastructure.adapter;

import com.microservices.netflix.auth.sso.domain.repository.IEmailVerificationTokenRepository;
import com.microservices.netflix.auth.sso.domain.model.token.EmailVerificationToken;
import com.microservices.netflix.auth.sso.infrastructure.repository.EmailVerificationTokenRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class EmailVerificationTokenRepositoryAdapter implements IEmailVerificationTokenRepository {

    private final EmailVerificationTokenRepository repository;

    public EmailVerificationTokenRepositoryAdapter(EmailVerificationTokenRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<EmailVerificationToken> findByToken(String token) {
        return repository.findByToken(token);
    }

    @Override
    public EmailVerificationToken save(EmailVerificationToken token) {
        return repository.save(token);
    }
}




