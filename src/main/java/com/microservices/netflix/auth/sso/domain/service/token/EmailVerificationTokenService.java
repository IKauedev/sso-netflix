package com.microservices.netflix.auth.sso.domain.service.token;

import com.microservices.netflix.auth.sso.application.port.in.EmailVerificationTokenUseCase;
import com.microservices.netflix.auth.sso.domain.model.token.TokenStatus;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.model.token.EmailVerificationToken;
import com.microservices.netflix.auth.sso.domain.repository.IEmailVerificationTokenRepository;
import com.microservices.netflix.auth.sso.domain.exception.token.InvalidTokenRequestException;
import com.microservices.netflix.auth.sso.domain.service.token.port.TokenDomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Application service for email verification token operations.
 * Coordinates between domain services and repositories.
 */
@Service
public class EmailVerificationTokenService implements EmailVerificationTokenUseCase {

    private static final Logger logger = LoggerFactory.getLogger(EmailVerificationTokenService.class);
    private final IEmailVerificationTokenRepository emailVerificationTokenRepository;
    private final TokenDomainService tokenDomainService;

    @Value("${app.token.email.verification.duration}")
    private Long emailVerificationTokenExpiryDuration;

    public EmailVerificationTokenService(IEmailVerificationTokenRepository emailVerificationTokenRepository,
            TokenDomainService tokenDomainService) {
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.tokenDomainService = tokenDomainService;
    }

    /**
     * Create an email verification token and persist it in the database.
     * Uses TokenDomainService for token creation logic.
     */
    @Override
    public void createVerificationToken(User user, String token) {
        EmailVerificationToken emailVerificationToken = tokenDomainService.createEmailVerificationToken(
                user, token, emailVerificationTokenExpiryDuration);
        logger.info("Generated Email verification token [{}]", emailVerificationToken);
        emailVerificationTokenRepository.save(emailVerificationToken);
    }

    /**
     * Updates an existing token in the database with a new expiration.
     */
    @Override
    public EmailVerificationToken updateExistingTokenWithNameAndExpiry(EmailVerificationToken existingToken) {
        existingToken.setTokenStatus(TokenStatus.STATUS_PENDING);
        existingToken.setExpiryDate(Instant.now().plusMillis(emailVerificationTokenExpiryDuration));
        logger.info("Updated Email verification token [{}]", existingToken);
        return save(existingToken);
    }

    /**
     * Finds an email verification token by the @NaturalId token.
     */
    @Override
    public Optional<EmailVerificationToken> findByToken(String token) {
        return emailVerificationTokenRepository.findByToken(token);
    }

    /**
     * Saves an email verification token in the repository.
     */
    @Override
    public EmailVerificationToken save(EmailVerificationToken emailVerificationToken) {
        return emailVerificationTokenRepository.save(emailVerificationToken);
    }

    /**
     * Generates a new random UUID to be used as the token for email verification.
     */
    @Override
    public String generateNewToken() {
        return UUID.randomUUID().toString();
    }

    /**
     * Verify whether the token provided has expired or not.
     * Uses TokenDomainService for expiration logic.
     */
    @Override
    public void verifyExpiration(EmailVerificationToken token) {
        if (tokenDomainService.isTokenExpired(token.getExpiryDate())) {
            throw new InvalidTokenRequestException("Email Verification Token", token.getToken(),
                    "Expired token. Please issue a new request");
        }
    }
}
