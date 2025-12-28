package com.microservices.netflix.auth.sso.application.port.in;

/**
 * Composite interface for all authentication-related use cases.
 * This interface aggregates all segmented use cases for backward compatibility.
 * 
 * For new code, prefer using the specific interfaces:
 * - {@link RegistrationUseCase} for user registration
 * - {@link AuthenticationUseCase} for login/authentication
 * - {@link PasswordManagementUseCase} for password operations
 * - {@link TokenManagementUseCase} for token refresh
 */
public interface AuthUseCase extends
                RegistrationUseCase,
                AuthenticationUseCase,
                PasswordManagementUseCase,
                TokenManagementUseCase {
}
