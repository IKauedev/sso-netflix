package com.microservices.netflix.auth.sso.domain.repository;

import com.microservices.netflix.auth.sso.domain.model.token.PasswordResetToken;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import java.util.List;
import java.util.Optional;

public interface IPasswordResetTokenRepository {
    Optional<PasswordResetToken> findByToken(String token);
    List<PasswordResetToken> findActiveTokensForUser(User user);
    PasswordResetToken save(PasswordResetToken token);
}




