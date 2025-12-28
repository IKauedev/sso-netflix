
package com.microservices.netflix.auth.sso.infrastructure.repository;

import com.microservices.netflix.auth.sso.domain.model.token.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {

    Optional<EmailVerificationToken> findByToken(String token);
}




