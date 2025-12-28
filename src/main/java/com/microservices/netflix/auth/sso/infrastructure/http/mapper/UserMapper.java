package com.microservices.netflix.auth.sso.infrastructure.http.mapper;

import com.microservices.netflix.auth.sso.application.dto.response.UserResponse;
import com.microservices.netflix.auth.sso.domain.model.user.User;

/**
 * Mapper for converting domain User to response DTOs
 */
public final class UserMapper {

    private UserMapper() {
        // Utility class
    }

    public static UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setActive(user.getActive());
        response.setEmailVerified(user.getEmailVerified());
        return response;
    }
}




