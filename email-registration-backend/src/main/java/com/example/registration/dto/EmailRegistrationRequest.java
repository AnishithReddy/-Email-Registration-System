package com.example.registration.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
public class EmailRegistrationRequest {
    @NotBlank(message="Email is required")
    @Pattern(regexp="^[a-z][a-z0-9._%+-]*@[a-z0-9.-]+\\.[a-z]{2,}$",message="Please enter a valid email address in the required format.")
    private String email;
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email=email;
    }
}