package com.microservices.netflix.auth.sso.domain.service.device;

import com.microservices.netflix.auth.sso.application.dto.request.DeviceInfo;
import com.microservices.netflix.auth.sso.application.port.in.UserDeviceUseCase;
import com.microservices.netflix.auth.sso.domain.exception.token.TokenRefreshException;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.model.device.UserDevice;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;
import com.microservices.netflix.auth.sso.domain.repository.IUserDeviceRepository;
import com.microservices.netflix.auth.sso.domain.service.device.port.DeviceDomainService;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Application service for user device operations.
 * Coordinates between domain services and repositories.
 */
@Service
public class UserDeviceService implements UserDeviceUseCase {

    private final IUserDeviceRepository userDeviceRepository;
    private final DeviceDomainService deviceDomainService;

    public UserDeviceService(IUserDeviceRepository userDeviceRepository,
            DeviceDomainService deviceDomainService) {
        this.userDeviceRepository = userDeviceRepository;
        this.deviceDomainService = deviceDomainService;
    }

    /**
     * Find the user device info by user id and device id.
     */
    @Override
    public Optional<UserDevice> findDeviceByUserId(Long userId, String deviceId) {
        return userDeviceRepository.findByUserIdAndDeviceId(userId, deviceId);
    }

    /**
     * Find the user device info by refresh token.
     */
    @Override
    public Optional<UserDevice> findByRefreshToken(RefreshToken refreshToken) {
        return userDeviceRepository.findByRefreshToken(refreshToken);
    }

    /**
     * Find device by user and device id.
     */
    @Override
    public Optional<UserDevice> findByUserAndDeviceId(User user, String deviceId) {
        return userDeviceRepository.findByUserIdAndDeviceId(user.getId(), deviceId);
    }

    /**
     * Creates a new user device.
     * Uses DeviceDomainService for device creation logic.
     */
    @Override
    public UserDevice createUserDevice(DeviceInfo deviceInfo) {
        return deviceDomainService.createDevice(
                deviceInfo.getDeviceId(),
                deviceInfo.getDeviceType(),
                deviceInfo.getNotificationToken());
    }

    /**
     * Check whether the user device corresponding to the token has refresh enabled.
     * Uses DeviceDomainService for validation logic.
     */
    @Override
    public void verifyRefreshAvailability(RefreshToken refreshToken) {
        UserDevice userDevice = findByRefreshToken(refreshToken)
                .orElseThrow(() -> new TokenRefreshException(refreshToken.getToken(),
                        "No device found for the matching token. Please login again"));

        if (!deviceDomainService.canRefresh(userDevice)) {
            throw new TokenRefreshException(refreshToken.getToken(),
                    "Refresh blocked for the device. Please login through a different device");
        }
    }
}
