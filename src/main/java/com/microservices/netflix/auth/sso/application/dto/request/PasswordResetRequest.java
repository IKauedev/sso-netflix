package com.microservices.netflix.auth.sso.application.dto.request;

import com.microservices.netflix.auth.sso.infrastructure.validation.annotation.MatchPassword;
import jakarta.validation.constraints.NotBlank;

@MatchPassword
public class PasswordResetRequest {

    @NotBlank(message = "Password cannot be blank")
    private String password;

    @NotBlank(message = "Confirm Password cannot be blank")
    private String confirmPassword;

    @NotBlank(message = "Token cannot be blank")
    private String token;

    @NotBlank(message = "Email cannot be blank")
    private String email;

    public PasswordResetRequest() {
    }

    public PasswordResetRequest(String password, String confirmPassword, String token, String email) {
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.token = token;
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "PasswordResetRequest{" +
                "password='[PROTECTED]'" +
                ", confirmPassword='[PROTECTED]'" +
                ", token='" + token + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}




