package com.microservices.netflix.auth.sso.domain.service.device.port;

import com.microservices.netflix.auth.sso.domain.model.device.DeviceType;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.model.device.UserDevice;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;

/**
 * Domain service interface for device-related business logic.
 * Contains pure domain logic for device management.
 */
public interface DeviceDomainService {

    /**
     * Creates a new user device.
     */
    UserDevice createDevice(String deviceId, DeviceType deviceType, String notificationToken);

    /**
     * Links a device to a user and refresh token.
     */
    void linkDeviceToUserAndToken(UserDevice device, User user, RefreshToken refreshToken);

    /**
     * Checks if a device can refresh its token.
     */
    boolean canRefresh(UserDevice device);

    /**
     * Deactivates refresh capability for a device.
     */
    void deactivateRefresh(UserDevice device);
}
