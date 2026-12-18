package com.example.registration.dto;
public class ApiResponse {
    private boolean success;
    private String message;
    private String email;
    public ApiResponse(){}
    public ApiResponse(boolean success,String message,String email) {
        this.success=success;
        this.message=message;
        this.email=email;
    }
    public boolean isSuccess() {
        return success;
    }
    public String getMessage() {
        return message;
    }
    public String getEmail() {
        return email;
    }
}