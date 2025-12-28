package com.microservices.netflix.auth.sso.application.dto.request;

import com.microservices.netflix.auth.sso.infrastructure.validation.annotation.NullOrNotBlank;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public class LoginRequest {

    @NullOrNotBlank(message = "Login Email can be null but not blank")
    private String email;

    @NotNull(message = "Login password cannot be blank")
    private String password;

    @Valid
    @NotNull(message = "Device info cannot be null")
    private DeviceInfo deviceInfo;

    public LoginRequest() {
    }

    public LoginRequest(String email, String password, DeviceInfo deviceInfo) {
        this.email = email;
        this.password = password;
        this.deviceInfo = deviceInfo;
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

    public DeviceInfo getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(DeviceInfo deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    @Override
    public String toString() {
        return "LoginRequest{" +
                "email='" + email + '\'' +
                ", password='[PROTECTED]'" +
                ", deviceInfo=" + deviceInfo +
                '}';
    }
}




