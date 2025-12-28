package com.microservices.netflix.auth.sso.application.dto.request;

import com.microservices.netflix.auth.sso.infrastructure.validation.annotation.NullOrNotBlank;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class RegistrationRequest {

    @NotBlank(message = "Registration email cannot be blank")
    private String email;

    @NotBlank(message = "Registration password cannot be blank")
    private String password;

    @NullOrNotBlank(message = "Registration username can not be blank")
    private String username;

    @NotNull(message = "Specify whether the user has to be registered as an admin or not")
    private Boolean registerAsAdmin;

    public RegistrationRequest() {
    }

    public RegistrationRequest(String email, String password, String username, Boolean registerAsAdmin) {
        this.email = email;
        this.password = password;
        this.username = username;
        this.registerAsAdmin = registerAsAdmin;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Boolean getRegisterAsAdmin() {
        return registerAsAdmin;
    }

    public void setRegisterAsAdmin(Boolean registerAsAdmin) {
        this.registerAsAdmin = registerAsAdmin;
    }

    @Override
    public String toString() {
        return "RegistrationRequest{" +
                "email='" + email + '\'' +
                ", password='[PROTECTED]'" +
                ", username='" + username + '\'' +
                ", registerAsAdmin=" + registerAsAdmin +
                '}';
    }
}




