package com.microservices.netflix.auth.sso.application.port.out;

import org.springframework.security.core.Authentication;

public interface AuthenticationManagerPort {
    Authentication authenticate(String username, String password);
}




