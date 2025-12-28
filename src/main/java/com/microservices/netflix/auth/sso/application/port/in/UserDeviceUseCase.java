package com.microservices.netflix.auth.sso.application.port.in;

import com.microservices.netflix.auth.sso.application.dto.request.DeviceInfo;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.model.device.UserDevice;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;

import java.util.Optional;

/**
 * Input port for user device use cases
 */
public interface UserDeviceUseCase {

    /**
     * Find user device by user id and device id
     */
    Optional<UserDevice> findDeviceByUserId(Long userId, String deviceId);

    /**
     * Find user device by refresh token
     */
    Optional<UserDevice> findByRefreshToken(RefreshToken refreshToken);

    /**
     * Find device by user and device info
     */
    Optional<UserDevice> findByUserAndDeviceId(User user, String deviceId);

    /**
     * Create user device
     */
    UserDevice createUserDevice(DeviceInfo deviceInfo);

    /**
     * Verify user device refresh token
     */
    void verifyRefreshAvailability(RefreshToken refreshToken);
}




