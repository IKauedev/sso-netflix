package com.microservices.netflix.auth.sso.application.port.out;

import com.microservices.netflix.auth.sso.domain.model.CustomUserDetails;

public interface TokenProviderPort {
    String generateToken(CustomUserDetails userDetails);

    String generateTokenFromUserId(Long userId);
}
