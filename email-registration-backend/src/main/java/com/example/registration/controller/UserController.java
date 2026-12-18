package com.example.registration.controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import com.example.registration.dto.ApiResponse;
import com.example.registration.dto.EmailRegistrationRequest;
import com.example.registration.dto.ForgotPasswordRequest;
import com.example.registration.dto.ResetPasswordRequest;
import com.example.registration.dto.SetPasswordRequest;
import com.example.registration.service.UserService;
@CrossOrigin(origins="http://localhost:4200")
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) {
        this.userService=userService;
    }
    @GetMapping("/exists")
    public boolean emailExists(@RequestParam String email) {
        return userService.emailExists(email);
    }
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody EmailRegistrationRequest request) {
        userService.registerPendingUser(request.getEmail());
        ApiResponse response=new ApiResponse(true,"Registration email sent. Check your inbox to complete registration.",request.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/password-creation")
    public ResponseEntity<ApiResponse> passwordCreation(@Valid @RequestBody SetPasswordRequest request) {
        userService.completeRegistration(request.getToken(),request.getPassword());
        ApiResponse response=new ApiResponse(true,"Registration completed successfully. Your email is verified and your password has been created.",null);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        userService.requestPasswordReset(request.getEmail());
        ApiResponse response=new ApiResponse(true,"If the user exists, Password resetting email is sent to his email inbox. Check your inbox to complete the process.",null);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request.getToken(),request.getPassword());
        ApiResponse response=new ApiResponse(true,"Password reset successfully. You can now log in using your new password.",null);
        return ResponseEntity.ok(response);
    }
}