package com.microservices.netflix.auth.sso.infrastructure.adapter;

import com.microservices.netflix.auth.sso.domain.repository.IUserDeviceRepository;
import com.microservices.netflix.auth.sso.domain.model.device.UserDevice;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;
import com.microservices.netflix.auth.sso.infrastructure.repository.UserDeviceRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserDeviceRepositoryAdapter implements IUserDeviceRepository {

    private final UserDeviceRepository repository;

    public UserDeviceRepositoryAdapter(UserDeviceRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<UserDevice> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<UserDevice> findByRefreshToken(RefreshToken refreshToken) {
        return repository.findByRefreshToken(refreshToken);
    }

    @Override
    public Optional<UserDevice> findByUserIdAndDeviceId(Long userId, String userDeviceId) {
        return repository.findByUserIdAndDeviceId(userId, userDeviceId);
    }

    @Override
    public UserDevice save(UserDevice userDevice) {
        return repository.save(userDevice);
    }
}




