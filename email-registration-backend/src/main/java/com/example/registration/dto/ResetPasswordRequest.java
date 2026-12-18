package com.example.registration.dto;
import jakarta.validation.constraints.NotBlank;
public class ResetPasswordRequest {
    @NotBlank(message="Reset token is required")
    private String token;
    @NotBlank(message="New password is required")
    private String password;
    public String getToken() {
        return token;
    }
    public void setToken(String token) {
        this.token=token;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password=password;
    }
}