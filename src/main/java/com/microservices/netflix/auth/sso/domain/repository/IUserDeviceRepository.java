package com.microservices.netflix.auth.sso.domain.repository;

import com.microservices.netflix.auth.sso.domain.model.device.UserDevice;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;
import java.util.Optional;

public interface IUserDeviceRepository {
    Optional<UserDevice> findById(Long id);
    Optional<UserDevice> findByRefreshToken(RefreshToken refreshToken);
    Optional<UserDevice> findByUserIdAndDeviceId(Long userId, String userDeviceId);
    UserDevice save(UserDevice userDevice);
}




