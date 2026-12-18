package com.example.registration.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public class SetPasswordRequest {
    @NotBlank(message="Token is required")
    private String token;
    @NotBlank(message="Password is required")
    @Size(min=8,max=72)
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