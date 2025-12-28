package com.microservices.netflix.auth.sso.domain.service.user;

import com.microservices.netflix.auth.sso.infrastructure.http.annotation.CurrentUser;
import com.microservices.netflix.auth.sso.application.port.in.RefreshTokenUseCase;
import com.microservices.netflix.auth.sso.application.port.in.UserDeviceUseCase;
import com.microservices.netflix.auth.sso.application.port.in.UserUseCase;
import com.microservices.netflix.auth.sso.domain.model.user.CustomUserDetails;
import com.microservices.netflix.auth.sso.domain.model.user.Role;
import com.microservices.netflix.auth.sso.domain.model.user.User;
import com.microservices.netflix.auth.sso.domain.model.device.UserDevice;
import com.microservices.netflix.auth.sso.domain.repository.IUserRepository;
import com.microservices.netflix.auth.sso.domain.exception.auth.UserLogoutException;
import com.microservices.netflix.auth.sso.domain.service.user.port.UserDomainService;
import com.microservices.netflix.auth.sso.application.dto.request.LogOutRequest;
import com.microservices.netflix.auth.sso.application.dto.request.RegistrationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Application service that orchestrates user operations.
 * Delegates domain logic to UserDomainService and coordinates with
 * repositories.
 */
@Service
public class UserService implements UserUseCase {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final PasswordEncoder passwordEncoder;
    private final IUserRepository userRepository;
    private final RoleService roleService;
    private final UserDeviceUseCase userDeviceService;
    private final RefreshTokenUseCase refreshTokenService;
    private final UserDomainService userDomainService;

    public UserService(PasswordEncoder passwordEncoder,
            IUserRepository userRepository,
            RoleService roleService,
            UserDeviceUseCase userDeviceService,
            RefreshTokenUseCase refreshTokenService,
            UserDomainService userDomainService) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.roleService = roleService;
        this.userDeviceService = userDeviceService;
        this.refreshTokenService = refreshTokenService;
        this.userDomainService = userDomainService;
    }

    /**
     * Finds a user in the database by username
     */
    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Finds a user in the database by email
     */
    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Find a user in db by id.
     */
    @Override
    public Optional<User> findById(Long Id) {
        return userRepository.findById(Id);
    }

    /**
     * Save the user to the database
     */
    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    /**
     * Check is the user exists given the email: naturalId
     */
    @Override
    public Boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Check is the user exists given the username: naturalId
     */
    @Override
    public Boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Creates a new user from the registration request.
     * Delegates domain logic to UserDomainService.
     */
    @Override
    public User createUser(RegistrationRequest registerRequest) {
        Boolean isNewUserAsAdmin = registerRequest.getRegisterAsAdmin();
        String encodedPassword = passwordEncoder.encode(registerRequest.getPassword());
        Set<Role> roles = getRolesForNewUser(isNewUserAsAdmin);

        return userDomainService.createUser(
                registerRequest.getEmail(),
                registerRequest.getUsername(),
                encodedPassword,
                roles
               );
    }

    /**
     * Performs a quick check to see what roles the new user could be assigned to.
     *
     * @return list of roles for the new user
     */
    private Set<Role> getRolesForNewUser(Boolean isToBeMadeAdmin) {
        Set<Role> newUserRoles = new HashSet<>(roleService.findAll());
        if (!isToBeMadeAdmin) {
            newUserRoles.removeIf(Role::isAdminRole);
        }
        logger.info("Setting user roles: " + newUserRoles);
        return newUserRoles;
    }

    /**
     * Log the given user out and delete the refresh token associated with it. If no
     * device
     * id is found matching the database for this user, throw a log out exception.
     */
    @Override
    public void logoutUser(@CurrentUser CustomUserDetails currentUser, LogOutRequest logOutRequest) {
        String deviceId = logOutRequest.getDeviceInfo().getDeviceId();
        UserDevice userDevice = userDeviceService.findDeviceByUserId(currentUser.getId(), deviceId)
                .filter(device -> device.getDeviceId().equals(deviceId))
                .orElseThrow(() -> new UserLogoutException(logOutRequest.getDeviceInfo().getDeviceId(),
                        "Invalid device Id supplied. No matching device found for the given user "));

        logger.info("Removing refresh token associated with device [" + userDevice + "]");
        refreshTokenService.deleteById(userDevice.getRefreshToken().getId());
    }
}
