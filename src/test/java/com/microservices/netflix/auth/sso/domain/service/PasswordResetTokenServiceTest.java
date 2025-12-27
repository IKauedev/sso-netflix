package com.microservices.netflix.auth.sso.domain.service;

import com.microservices.netflix.auth.sso.domain.model.PasswordResetToken;
import com.microservices.netflix.auth.sso.domain.model.User;
import com.microservices.netflix.auth.sso.domain.repository.IPasswordResetTokenRepository;
import com.microservices.netflix.auth.sso.domain.service.PasswordResetTokenService;
import com.microservices.netflix.auth.sso.domain.service.port.TokenDomainService;
import com.microservices.netflix.auth.sso.domain.exception.InvalidTokenRequestException;
import com.microservices.netflix.auth.sso.domain.exception.ResourceNotFoundException;
import com.microservices.netflix.auth.sso.application.dto.request.PasswordResetRequest;
import com.google.common.collect.ImmutableList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PasswordResetTokenServiceTest {

    @Mock
    private IPasswordResetTokenRepository repository;

    @Mock
    private TokenDomainService tokenDomainService;

    private PasswordResetTokenService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        this.service = new PasswordResetTokenService(repository, tokenDomainService);
        ReflectionTestUtils.setField(service, "expiration", 100L);
    }

    private PasswordResetToken createTestToken(User user) {
        PasswordResetToken token = new PasswordResetToken();
        token.setToken("test-token-" + System.currentTimeMillis());
        token.setExpiryDate(Instant.now().plusMillis(100L));
        token.setClaimed(false);
        token.setActive(true);
        token.setUser(user);
        return token;
    }

    @Test
    void testGetValidTokenWhenTokenDoesNotExist() {
        User user = new User();
        PasswordResetRequest request = new PasswordResetRequest();
        request.setToken("T1");

        doReturn(Optional.empty()).when(repository).findByToken("T1");
        when(tokenDomainService.isTokenExpired(any())).thenReturn(false);

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> service.getValidToken(request));

        assertTrue(ex.getMessage().contains("T1"));
        verify(repository, times(1)).findByToken("T1");
    }

    @Test
    void testGetValidTokenWhenTokenExists() {
        User user = new User();
        user.setEmail("E1");
        PasswordResetRequest request = new PasswordResetRequest();
        request.setEmail("E1");
        request.setToken("T1");

        PasswordResetToken token = createTestToken(user);
        doReturn(Optional.of(token)).when(repository).findByToken("T1");
        when(tokenDomainService.isTokenExpired(any())).thenReturn(false);

        PasswordResetToken validToken = service.getValidToken(request);

        assertEquals(token, validToken);
        assertEquals(user, validToken.getUser());
        verify(repository, times(1)).findByToken("T1");
    }

    @Test
    void testCreateToken() {
        User user = new User();
        PasswordResetToken expectedToken = createTestToken(user);

        when(tokenDomainService.createPasswordResetToken(any(), any(), any())).thenReturn(expectedToken);
        doAnswer(invocation -> invocation.getArguments()[0]).when(repository).save(any());

        Optional<PasswordResetToken> tokenOpt = service.createToken(user);
        assertTrue(tokenOpt.isPresent());

        PasswordResetToken token = tokenOpt.get();
        verify(repository, times(1)).save(token);

        assertTrue(token.getExpiryDate().isAfter(Instant.now()));
        assertFalse(token.getToken().isEmpty());
        assertFalse(token.getClaimed());
        assertTrue(token.getActive());
        assertEquals(user, token.getUser());
    }

    @Test
    void testClaimToken() {
        User user = new User();
        PasswordResetToken unusedTokenA = createTestToken(user);
        PasswordResetToken unusedTokenB = createTestToken(user);
        PasswordResetToken unusedTokenC = createTestToken(user);

        when(repository.findActiveTokensForUser(user)).thenReturn(ImmutableList.of(
                unusedTokenA, unusedTokenB, unusedTokenC));

        // we are using tokenB, hence it should be marked as "claimed"
        PasswordResetToken claimedToken = service.claimToken(unusedTokenB);
        verify(repository, times(1)).findActiveTokensForUser(user);
        verify(tokenDomainService, times(1)).claimPasswordResetToken(unusedTokenB);
        assertEquals(unusedTokenB, claimedToken);
        assertEquals(user, claimedToken.getUser());

        // all tokens should be marked inactive regardless of claimed/unclaimed
        assertFalse(unusedTokenA.getActive());
        assertFalse(unusedTokenC.getActive());
    }

    @Test
    void testVerifyExpirationWhenTokenIsExpired() {
        PasswordResetToken token = mock(PasswordResetToken.class, Mockito.RETURNS_DEEP_STUBS);
        when(token.getExpiryDate()).thenReturn(Instant.now().minusSeconds(10));
        when(tokenDomainService.isTokenExpired(any())).thenReturn(true);

        InvalidTokenRequestException ex = assertThrows(InvalidTokenRequestException.class,
                () -> ReflectionTestUtils.invokeMethod(service, "verifyExpiration", token));
        assertTrue(ex.getMessage().contains("Expired token. Please issue a new request"));
    }

    @Test
    void testVerifyExpirationWhenTokenIsMarkedInactive() {
        PasswordResetToken token = mock(PasswordResetToken.class, Mockito.RETURNS_DEEP_STUBS);
        when(token.getExpiryDate()).thenReturn(Instant.now().plusSeconds(10));
        when(token.getActive()).thenReturn(false);
        when(tokenDomainService.isTokenExpired(any())).thenReturn(false);

        InvalidTokenRequestException ex = assertThrows(InvalidTokenRequestException.class,
                () -> ReflectionTestUtils.invokeMethod(service, "verifyExpiration", token));
        assertTrue(ex.getMessage().contains("Token was marked inactive"));
    }

    @Test
    void testMatchEmailWhenEmailMatches() {
        PasswordResetToken token = mock(PasswordResetToken.class, Mockito.RETURNS_DEEP_STUBS);
        when(token.getUser().getEmail()).thenReturn("email-1");

        PasswordResetRequest request = new PasswordResetRequest();
        request.setEmail("email-1");
        assertAll(() -> ReflectionTestUtils.invokeMethod(service, "matchEmail", token, request.getEmail()));
    }

    @Test
    void testMatchEmailWhenEmailDoesNotMatch() {
        PasswordResetToken token = mock(PasswordResetToken.class, Mockito.RETURNS_DEEP_STUBS);
        when(token.getUser().getEmail()).thenReturn("email-1");

        PasswordResetRequest request = new PasswordResetRequest();
        request.setEmail("email-2");
        InvalidTokenRequestException ex = assertThrows(InvalidTokenRequestException.class,
                () -> ReflectionTestUtils.invokeMethod(service, "matchEmail", token, request.getEmail()));
        assertTrue(ex.getMessage().contains("Token is invalid for the given user email-2"));
    }
}
