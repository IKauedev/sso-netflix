package com.microservices.netflix.auth.sso.domain.repository;

import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;
import java.util.Optional;

public interface IRefreshTokenRepository {
    Optional<RefreshToken> findById(Long id);
    Optional<RefreshToken> findByToken(String token);
    RefreshToken save(RefreshToken token);
    void deleteById(Long id);
}




