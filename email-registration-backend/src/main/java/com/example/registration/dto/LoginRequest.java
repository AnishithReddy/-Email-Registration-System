package com.example.registration.dto;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
public class LoginRequest {
    @NotBlank(message="Email is required")
    @Pattern(regexp="^[a-z][a-z0-9._%+-]*@[a-z0-9.-]+\\.[a-z]{2,}$",message="Please enter a valid email address in the required format.")
    private String email;
    @NotBlank(message="Password is required")
    private String password;
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email=email;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password=password;
    }
}