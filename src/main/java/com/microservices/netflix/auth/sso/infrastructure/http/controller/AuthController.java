package com.microservices.netflix.auth.sso.infrastructure.http.controller;

import com.microservices.netflix.auth.sso.application.dto.request.LoginRequest;
import com.microservices.netflix.auth.sso.application.dto.request.PasswordResetLinkRequest;
import com.microservices.netflix.auth.sso.application.dto.request.PasswordResetRequest;
import com.microservices.netflix.auth.sso.application.dto.request.RegistrationRequest;
import com.microservices.netflix.auth.sso.application.dto.request.TokenRefreshRequest;
import com.microservices.netflix.auth.sso.application.dto.response.ApiResponse;
import com.microservices.netflix.auth.sso.application.dto.response.JwtAuthenticationResponse;
import com.microservices.netflix.auth.sso.application.port.in.AuthenticationUseCase;
import com.microservices.netflix.auth.sso.application.port.in.PasswordManagementUseCase;
import com.microservices.netflix.auth.sso.application.port.in.RegistrationUseCase;
import com.microservices.netflix.auth.sso.application.port.in.TokenManagementUseCase;
import com.microservices.netflix.auth.sso.domain.event.OnGenerateResetLinkEvent;
import com.microservices.netflix.auth.sso.domain.event.OnRegenerateEmailVerificationEvent;
import com.microservices.netflix.auth.sso.domain.event.OnUserAccountChangeEvent;
import com.microservices.netflix.auth.sso.domain.event.OnUserRegistrationCompleteEvent;
import com.microservices.netflix.auth.sso.domain.exception.token.InvalidTokenRequestException;
import com.microservices.netflix.auth.sso.domain.exception.auth.PasswordResetException;
import com.microservices.netflix.auth.sso.domain.exception.auth.PasswordResetLinkException;
import com.microservices.netflix.auth.sso.domain.exception.token.TokenRefreshException;
import com.microservices.netflix.auth.sso.domain.exception.auth.UserLoginException;
import com.microservices.netflix.auth.sso.domain.exception.auth.UserRegistrationException;
import com.microservices.netflix.auth.sso.domain.model.user.CustomUserDetails;
import com.microservices.netflix.auth.sso.domain.model.token.EmailVerificationToken;
import com.microservices.netflix.auth.sso.domain.model.token.RefreshToken;
import com.microservices.netflix.auth.sso.infrastructure.security.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Optional;

/**
 * REST Controller for authentication-related endpoints.
 * Uses specific use case interfaces for better separation of concerns.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authorization Rest API", description = "Defines endpoints that can be hit only when the user is not logged in. It's not secured by default.")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final RegistrationUseCase registrationUseCase;
    private final AuthenticationUseCase authenticationUseCase;
    private final PasswordManagementUseCase passwordManagementUseCase;
    private final TokenManagementUseCase tokenManagementUseCase;
    private final JwtTokenProvider tokenProvider;
    private final ApplicationEventPublisher applicationEventPublisher;

    public AuthController(
            RegistrationUseCase registrationUseCase,
            AuthenticationUseCase authenticationUseCase,
            PasswordManagementUseCase passwordManagementUseCase,
            TokenManagementUseCase tokenManagementUseCase,
            JwtTokenProvider tokenProvider,
            ApplicationEventPublisher applicationEventPublisher) {
        this.registrationUseCase = registrationUseCase;
        this.authenticationUseCase = authenticationUseCase;
        this.passwordManagementUseCase = passwordManagementUseCase;
        this.tokenManagementUseCase = tokenManagementUseCase;
        this.tokenProvider = tokenProvider;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Operation(summary = "Checks if the given email is in use")
    @GetMapping("/checkEmailInUse")
    public ResponseEntity<ApiResponse> checkEmailInUse(
            @Param(value = "Email id to check against") @RequestParam("email") String email) {
        Boolean emailExists = registrationUseCase.emailAlreadyExists(email);
        return ResponseEntity.ok(new ApiResponse(true, emailExists.toString()));
    }

    @Operation(summary = "Checks if the given username is in use")
    @GetMapping("/checkUsernameInUse")
    public ResponseEntity<ApiResponse> checkUsernameInUse(
            @Param(value = "Username to check against") @RequestParam("username") String username) {
        Boolean usernameExists = registrationUseCase.usernameAlreadyExists(username);
        return ResponseEntity.ok(new ApiResponse(true, usernameExists.toString()));
    }

    @PostMapping("/login")
    @Operation(summary = "Logs the user in to the system and return the auth tokens")
    public ResponseEntity<JwtAuthenticationResponse> authenticateUser(
            @Param(value = "The LoginRequest payload") @Valid @RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationUseCase.authenticateUser(loginRequest)
                .orElseThrow(() -> new UserLoginException("Couldn't login user [" + loginRequest + "]"));

        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        log.info("Logged in User returned [API]: {}", customUserDetails.getUsername());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        return authenticationUseCase.createAndPersistRefreshTokenForDevice(authentication, loginRequest)
                .map(RefreshToken::getToken)
                .map(refreshToken -> {
                    String jwtToken = authenticationUseCase.generateToken(customUserDetails);
                    return ResponseEntity.ok(new JwtAuthenticationResponse(jwtToken, refreshToken,
                            tokenProvider.getExpiryDuration()));
                })
                .orElseThrow(() -> new UserLoginException("Couldn't create refresh token for: [" + loginRequest + "]"));
    }

    @PostMapping("/register")
    @Operation(summary = "Registers the user and publishes an event to generate the email verification")
    public ResponseEntity<ApiResponse> registerUser(
            @Param(value = "The RegistrationRequest payload") @Valid @RequestBody RegistrationRequest registrationRequest) {

        return registrationUseCase.registerUser(registrationRequest)
                .map(user -> {
                    UriComponentsBuilder urlBuilder = ServletUriComponentsBuilder
                            .fromCurrentContextPath().path("/api/auth/registrationConfirmation");
                    OnUserRegistrationCompleteEvent onUserRegistrationCompleteEvent = new OnUserRegistrationCompleteEvent(
                            user, urlBuilder);
                    applicationEventPublisher.publishEvent(onUserRegistrationCompleteEvent);
                    log.info("Registered User returned [API]: {}", user);
                    return ResponseEntity.ok(new ApiResponse(true,
                            "User registered successfully. Check your email for verification"));
                })
                .orElseThrow(() -> new UserRegistrationException(registrationRequest.getEmail(),
                        "Missing user object in database"));
    }

    @PostMapping("/password/resetlink")
    @Operation(summary = "Receive the reset link request and publish event to send mail containing the password reset link")
    public ResponseEntity<ApiResponse> resetLink(
            @Param(value = "The PasswordResetLinkRequest payload") @Valid @RequestBody PasswordResetLinkRequest passwordResetLinkRequest) {

        return passwordManagementUseCase.generatePasswordResetToken(passwordResetLinkRequest)
                .map(passwordResetToken -> {
                    UriComponentsBuilder urlBuilder = ServletUriComponentsBuilder
                            .fromCurrentContextPath().path("/api/auth/password/reset");
                    OnGenerateResetLinkEvent generateResetLinkMailEvent = new OnGenerateResetLinkEvent(
                            passwordResetToken, urlBuilder);
                    applicationEventPublisher.publishEvent(generateResetLinkMailEvent);
                    return ResponseEntity.ok(new ApiResponse(true, "Password reset link sent successfully"));
                })
                .orElseThrow(() -> new PasswordResetLinkException(passwordResetLinkRequest.getEmail(),
                        "Couldn't create a valid token"));
    }

    @PostMapping("/password/reset")
    @Operation(summary = "Reset the password after verification and publish an event to send the acknowledgement email")
    public ResponseEntity<ApiResponse> resetPassword(
            @Param(value = "The PasswordResetRequest payload") @Valid @RequestBody PasswordResetRequest passwordResetRequest) {

        return passwordManagementUseCase.resetPassword(passwordResetRequest)
                .map(changedUser -> {
                    OnUserAccountChangeEvent onPasswordChangeEvent = new OnUserAccountChangeEvent(changedUser,
                            "Reset Password", "Changed Successfully");
                    applicationEventPublisher.publishEvent(onPasswordChangeEvent);
                    return ResponseEntity.ok(new ApiResponse(true, "Password changed successfully"));
                })
                .orElseThrow(() -> new PasswordResetException(passwordResetRequest.getToken(),
                        "Error in resetting password"));
    }

    @GetMapping("/registrationConfirmation")
    @Operation(summary = "Confirms the email verification token that has been generated for the user during registration")
    public ResponseEntity<ApiResponse> confirmRegistration(
            @Param(value = "the token that was sent to the user email") @RequestParam("token") String token) {

        return registrationUseCase.confirmEmailRegistration(token)
                .map(user -> ResponseEntity.ok(new ApiResponse(true, "User verified successfully")))
                .orElseThrow(() -> new InvalidTokenRequestException("Email Verification Token", token,
                        "Failed to confirm. Please generate a new email verification request"));
    }

    @GetMapping("/resendRegistrationToken")
    @Operation(summary = "Resend the email registration with an updated token expiry")
    public ResponseEntity<ApiResponse> resendRegistrationToken(
            @Param(value = "the initial token that was sent to the user email after registration") @RequestParam("token") String existingToken) {

        EmailVerificationToken newEmailToken = registrationUseCase.recreateRegistrationToken(existingToken)
                .orElseThrow(() -> new InvalidTokenRequestException("Email Verification Token", existingToken,
                        "User is already registered. No need to re-generate token"));

        return Optional.ofNullable(newEmailToken.getUser())
                .map(registeredUser -> {
                    UriComponentsBuilder urlBuilder = ServletUriComponentsBuilder
                            .fromCurrentContextPath().path("/api/auth/registrationConfirmation");
                    OnRegenerateEmailVerificationEvent regenerateEmailVerificationEvent = new OnRegenerateEmailVerificationEvent(
                            registeredUser, urlBuilder, newEmailToken);
                    applicationEventPublisher.publishEvent(regenerateEmailVerificationEvent);
                    return ResponseEntity.ok(new ApiResponse(true, "Email verification resent successfully"));
                })
                .orElseThrow(() -> new InvalidTokenRequestException("Email Verification Token", existingToken,
                        "No user associated with this request. Re-verification denied"));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh the expired jwt authentication by issuing a token refresh request")
    public ResponseEntity<JwtAuthenticationResponse> refreshJwtToken(
            @Param(value = "The TokenRefreshRequest payload") @Valid @RequestBody TokenRefreshRequest tokenRefreshRequest) {

        return tokenManagementUseCase.refreshJwtToken(tokenRefreshRequest)
                .map(updatedToken -> {
                    String refreshToken = tokenRefreshRequest.getRefreshToken();
                    log.info("Created new Jwt Auth token: {}", updatedToken);
                    return ResponseEntity.ok(new JwtAuthenticationResponse(updatedToken, refreshToken,
                            tokenProvider.getExpiryDuration()));
                })
                .orElseThrow(() -> new TokenRefreshException(tokenRefreshRequest.getRefreshToken(),
                        "Unexpected error during token refresh. Please logout and login again."));
    }
}




