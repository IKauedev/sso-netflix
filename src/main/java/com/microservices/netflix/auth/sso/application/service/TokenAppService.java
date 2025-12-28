package com.microservices.netflix.auth.sso.application.service;

import com.microservices.netflix.auth.sso.application.dto.request.TokenRefreshRequest;
import com.microservices.netflix.auth.sso.application.port.in.RefreshTokenUseCase;
import com.microservices.netflix.auth.sso.application.port.in.TokenManagementUseCase;
import com.microservices.netflix.auth.sso.application.port.in.UserDeviceUseCase;
import com.microservices.netflix.auth.sso.application.port.out.TokenProviderPort;
import com.microservices.netflix.auth.sso.domain.exception.token.TokenRefreshException;
import com.microservices.netflix.auth.sso.domain.model.user.CustomUserDetails;
import com.microservices.netflix.auth.sso.domain.model.device.UserDevice;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Application Service for token management use cases.
 */
@Service
@Transactional
public class TokenAppService implements TokenManagementUseCase {

    private static final Logger logger = LoggerFactory.getLogger(TokenAppService.class);

    private final TokenProviderPort tokenProvider;
    private final RefreshTokenUseCase refreshTokenService;
    private final UserDeviceUseCase userDeviceService;

    public TokenAppService(TokenProviderPort tokenProvider,
            RefreshTokenUseCase refreshTokenService,
            UserDeviceUseCase userDeviceService) {
        this.tokenProvider = tokenProvider;
        this.refreshTokenService = refreshTokenService;
        this.userDeviceService = userDeviceService;
    }

    @Override
    public Optional<String> refreshJwtToken(TokenRefreshRequest tokenRefreshRequest) {
        String requestRefreshToken = tokenRefreshRequest.getRefreshToken();
        logger.info("Refreshing JWT token");

        return Optional.of(refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshToken -> {
                    refreshTokenService.verifyExpiration(refreshToken);
                    userDeviceService.verifyRefreshAvailability(refreshToken);
                    refreshTokenService.increaseCount(refreshToken);
                    return refreshToken;
                })
                .map(RefreshToken::getUserDevice)
                .map(UserDevice::getUser)
                .map(CustomUserDetails::new)
                .map(tokenProvider::generateToken))
                .orElseThrow(() -> new TokenRefreshException(requestRefreshToken,
                        "Missing refresh token in database. Please login again"));
    }
}




