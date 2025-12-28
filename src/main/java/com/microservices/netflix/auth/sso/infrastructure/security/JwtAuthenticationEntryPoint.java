package com.microservices.netflix.auth.sso.infrastructure.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservices.netflix.auth.sso.application.dto.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

        private static final Logger logger = LogManager.getLogger(JwtAuthenticationEntryPoint.class);
        private final ObjectMapper objectMapper = new ObjectMapper();

        @Override
        public void commence(HttpServletRequest request, HttpServletResponse response,
                        AuthenticationException authException) throws IOException {
                logger.error("User is unauthorized. Routing from the entry point");

                String message = (authException.getCause() != null) ? authException.getCause().getMessage()
                                : authException.getMessage();

                ApiResponse apiResponse = new ApiResponse(false, message,
                                authException.getClass().getSimpleName(), request.getRequestURI());

                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
        }
}
