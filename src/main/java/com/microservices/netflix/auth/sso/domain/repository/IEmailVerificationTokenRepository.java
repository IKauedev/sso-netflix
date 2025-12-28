package com.microservices.netflix.auth.sso.domain.repository;

import com.microservices.netflix.auth.sso.domain.model.token.EmailVerificationToken;
import java.util.Optional;

public interface IEmailVerificationTokenRepository {
    Optional<EmailVerificationToken> findByToken(String token);
    EmailVerificationToken save(EmailVerificationToken token);
}




