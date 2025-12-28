package com.microservices.netflix.auth.sso.application.service;

import com.microservices.netflix.auth.sso.application.dto.request.DeviceInfo;
import com.microservices.netflix.auth.sso.application.dto.request.LoginRequest;
import com.microservices.netflix.auth.sso.application.port.in.AuthenticationUseCase;
import com.microservices.netflix.auth.sso.application.port.in.RefreshTokenUseCase;
import com.microservices.netflix.auth.sso.application.port.in.UserDeviceUseCase;
import com.microservices.netflix.auth.sso.application.port.out.AuthenticationManagerPort;
import com.microservices.netflix.auth.sso.application.port.out.TokenProviderPort;
import com.microservices.netflix.auth.sso.domain.model.user.CustomUserDetails;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.model.device.UserDevice;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Application Service for authentication use cases.
 */
@Service
@Transactional
public class AuthenticationAppService implements AuthenticationUseCase {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationAppService.class);

    private final TokenProviderPort tokenProvider;
    private final AuthenticationManagerPort authenticationManager;
    private final UserDeviceUseCase userDeviceService;
    private final RefreshTokenUseCase refreshTokenService;

    public AuthenticationAppService(TokenProviderPort tokenProvider,
            AuthenticationManagerPort authenticationManager,
            UserDeviceUseCase userDeviceService,
            RefreshTokenUseCase refreshTokenService) {
        this.tokenProvider = tokenProvider;
        this.authenticationManager = authenticationManager;
        this.userDeviceService = userDeviceService;
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    public Optional<Authentication> authenticateUser(LoginRequest loginRequest) {
        logger.info("Authenticating user with email: {}", loginRequest.getEmail());
        return Optional.ofNullable(authenticationManager.authenticate(
                loginRequest.getEmail(), loginRequest.getPassword()));
    }

    @Override
    public String generateToken(CustomUserDetails customUserDetails) {
        return tokenProvider.generateToken(customUserDetails);
    }

    @Override
    public Optional<RefreshToken> createAndPersistRefreshTokenForDevice(Authentication authentication,
            LoginRequest loginRequest) {
        User currentUser = (User) authentication.getPrincipal();
        DeviceInfo deviceInfo = loginRequest.getDeviceInfo();
        String deviceId = deviceInfo.getDeviceId();

        // Remove existing refresh token for this device if exists
        userDeviceService.findByUserAndDeviceId(currentUser, deviceId)
                .map(UserDevice::getRefreshToken)
                .map(RefreshToken::getId)
                .ifPresent(refreshTokenService::deleteById);

        // Create new device and refresh token
        UserDevice userDevice = userDeviceService.createUserDevice(deviceInfo);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken();
        userDevice.setUser(currentUser);
        userDevice.setRefreshToken(refreshToken);
        refreshToken.setUserDevice(userDevice);
        refreshToken = refreshTokenService.save(refreshToken);

        logger.info("Created refresh token for user [{}] on device [{}]", currentUser.getEmail(), deviceId);
        return Optional.ofNullable(refreshToken);
    }
}




