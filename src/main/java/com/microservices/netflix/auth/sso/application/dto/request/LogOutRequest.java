package com.microservices.netflix.auth.sso.application.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public class LogOutRequest {

    @Valid
    @NotNull(message = "Device info cannot be null")
    private DeviceInfo deviceInfo;

    public LogOutRequest() {
    }

    public LogOutRequest(DeviceInfo deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public DeviceInfo getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(DeviceInfo deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    @Override
    public String toString() {
        return "LogOutRequest{" +
                "deviceInfo=" + deviceInfo +
                '}';
    }
}




