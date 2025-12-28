package com.microservices.netflix.auth.sso.application.dto.response;

public class ApiResponse {

    private Boolean success;
    private String message;
    private String cause;
    private String path;

    public ApiResponse(Boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public ApiResponse(Boolean success, String message, String cause, String path) {
        this.success = success;
        this.message = message;
        this.cause = cause;
        this.path = path;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCause() {
        return cause;
    }

    public void setCause(String cause) {
        this.cause = cause;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    @Override
    public String toString() {
        return "ApiResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", cause='" + cause + '\'' +
                ", path='" + path + '\'' +
                '}';
    }
}




