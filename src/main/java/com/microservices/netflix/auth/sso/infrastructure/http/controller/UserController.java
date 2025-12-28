package com.microservices.netflix.auth.sso.infrastructure.http.controller;

import com.microservices.netflix.auth.sso.application.dto.request.LogOutRequest;
import com.microservices.netflix.auth.sso.application.dto.request.UpdatePasswordRequest;
import com.microservices.netflix.auth.sso.application.dto.response.ApiResponse;
import com.microservices.netflix.auth.sso.application.dto.response.UserResponse;
import com.microservices.netflix.auth.sso.application.port.in.PasswordManagementUseCase;
import com.microservices.netflix.auth.sso.application.port.in.UserUseCase;
import com.microservices.netflix.auth.sso.domain.event.OnUserAccountChangeEvent;
import com.microservices.netflix.auth.sso.domain.event.OnUserLogoutSuccessEvent;
import com.microservices.netflix.auth.sso.domain.exception.auth.UpdatePasswordException;
import com.microservices.netflix.auth.sso.domain.model.user.CustomUserDetails;
import com.microservices.netflix.auth.sso.infrastructure.http.annotation.CurrentUser;
import com.microservices.netflix.auth.sso.infrastructure.http.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for user-related endpoints.
 * Uses specific use case interfaces for better separation of concerns.
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "User Rest API", description = "Defines endpoints for the logged in user. It's secured by default")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserUseCase userUseCase;
    private final PasswordManagementUseCase passwordManagementUseCase;
    private final ApplicationEventPublisher applicationEventPublisher;

    public UserController(
            UserUseCase userUseCase,
            PasswordManagementUseCase passwordManagementUseCase,
            ApplicationEventPublisher applicationEventPublisher) {
        this.userUseCase = userUseCase;
        this.passwordManagementUseCase = passwordManagementUseCase;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Returns the current user profile")
    public ResponseEntity<UserResponse> getUserProfile(@CurrentUser CustomUserDetails currentUser) {
        logger.info("{} has role: {}", currentUser.getEmail(), currentUser.getRoles());
        return userUseCase.findByUsername(currentUser.getUsername())
                .map(UserMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/admins")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Returns the list of configured admins. Requires ADMIN Access")
    public ResponseEntity<String> getAllAdmins() {
        logger.info("Inside secured resource with admin");
        return ResponseEntity.ok("Hello. This is about admins");
    }

    @PostMapping("/password/update")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Allows the user to change his password once logged in by supplying the correct current password")
    public ResponseEntity<ApiResponse> updateUserPassword(
            @CurrentUser CustomUserDetails customUserDetails,
            @Param(value = "The UpdatePasswordRequest payload") @Valid @RequestBody UpdatePasswordRequest updatePasswordRequest) {

        return passwordManagementUseCase.updatePassword(customUserDetails, updatePasswordRequest)
                .map(updatedUser -> {
                    OnUserAccountChangeEvent onUserPasswordChangeEvent = new OnUserAccountChangeEvent(updatedUser,
                            "Update Password", "Change successful");
                    applicationEventPublisher.publishEvent(onUserPasswordChangeEvent);
                    return ResponseEntity.ok(new ApiResponse(true, "Password changed successfully"));
                })
                .orElseThrow(() -> new UpdatePasswordException("--Empty--", "No such user present."));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logs the specified user device and clears the refresh tokens associated with it")
    public ResponseEntity<ApiResponse> logoutUser(
            @CurrentUser CustomUserDetails customUserDetails,
            @Param(value = "The LogOutRequest payload") @Valid @RequestBody LogOutRequest logOutRequest) {

        userUseCase.logoutUser(customUserDetails, logOutRequest);
        Object credentials = SecurityContextHolder.getContext().getAuthentication().getCredentials();

        OnUserLogoutSuccessEvent logoutSuccessEvent = new OnUserLogoutSuccessEvent(
                customUserDetails.getEmail(), credentials.toString(), logOutRequest);
        applicationEventPublisher.publishEvent(logoutSuccessEvent);
        return ResponseEntity.ok(new ApiResponse(true, "Log out successful"));
    }
}




