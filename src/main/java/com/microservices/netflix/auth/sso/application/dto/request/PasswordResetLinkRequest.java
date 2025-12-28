package com.microservices.netflix.auth.sso.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public class PasswordResetLinkRequest {

    @NotBlank(message = "Email cannot be blank")
    private String email;

    public PasswordResetLinkRequest() {
    }

    public PasswordResetLinkRequest(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "PasswordResetLinkRequest{" +
                "email='" + email + '\'' +
                '}';
    }
}




