package com.microservices.netflix.auth.sso.infrastructure.security;

import com.microservices.netflix.auth.sso.application.port.out.AuthenticationManagerPort;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationManagerAdapter implements AuthenticationManagerPort {

    private final AuthenticationManager authenticationManager;

    public AuthenticationManagerAdapter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Override
    public Authentication authenticate(String email, String password) {
        return authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password));
    }
}
