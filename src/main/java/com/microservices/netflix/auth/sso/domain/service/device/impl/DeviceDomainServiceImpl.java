package com.microservices.netflix.auth.sso.domain.service.device.impl;

import com.microservices.netflix.auth.sso.domain.model.device.DeviceType;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.model.device.UserDevice;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;
import com.microservices.netflix.auth.sso.domain.service.device.port.DeviceDomainService;
import org.springframework.stereotype.Service;

/**
 * Domain service implementation for device-related business logic.
 * Contains pure domain logic for device management.
 */
@Service
public class DeviceDomainServiceImpl implements DeviceDomainService {

    @Override
    public UserDevice createDevice(String deviceId, DeviceType deviceType, String notificationToken) {
        UserDevice device = new UserDevice();
        device.setDeviceId(deviceId);
        device.setDeviceType(deviceType);
        device.setNotificationToken(notificationToken);
        device.setRefreshActive(true);
        return device;
    }

    @Override
    public void linkDeviceToUserAndToken(UserDevice device, User user, RefreshToken refreshToken) {
        device.setUser(user);
        device.setRefreshToken(refreshToken);
        refreshToken.setUserDevice(device);
    }

    @Override
    public boolean canRefresh(UserDevice device) {
        return device != null && device.getRefreshActive();
    }

    @Override
    public void deactivateRefresh(UserDevice device) {
        device.setRefreshActive(false);
    }
}
