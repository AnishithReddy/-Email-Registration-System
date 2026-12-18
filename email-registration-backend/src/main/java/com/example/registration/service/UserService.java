package com.example.registration.service;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.registration.entity.User;
import com.example.registration.exception.DuplicateEmailException;
import com.example.registration.repository.UserRepository;
@Service
public class UserService {
    private final UserRepository userRepository;
    private final VerificationTokenService tokenService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    public UserService(UserRepository userRepository,VerificationTokenService tokenService,EmailService emailService,PasswordEncoder passwordEncoder) {
        this.userRepository=userRepository;
        this.tokenService=tokenService;
        this.emailService=emailService;
        this.passwordEncoder=passwordEncoder;
    }
    public boolean emailExists(String email) {
        String normalizedEmail=email.trim().toLowerCase(Locale.ROOT);
        return userRepository.existsByEmail(normalizedEmail);
    }
    @Transactional
    public void registerPendingUser(String email) {
        String normalizedEmail=email.trim().toLowerCase(Locale.ROOT);
        Optional<User> existingUser=userRepository.findByEmail(normalizedEmail);
        if(existingUser.isPresent()) {
            User user=existingUser.get();
            if(Boolean.TRUE.equals(user.getEmailVerified())) {
                throw new DuplicateEmailException("User Already Exists.");
            }
            LocalDateTime expiry=user.getTokenExpiry();
            if(expiry==null || expiry.isAfter(LocalDateTime.now())) {
                throw new DuplicateEmailException("A registration link has already been sent to this email.");
            }
            userRepository.delete(user);
            userRepository.flush();
        }
        String token=tokenService.generateToken();
        String tokenHash=tokenService.hashToken(token);
        User user=new User();
        user.setEmail(normalizedEmail);
        user.setEmailVerified(false);
        user.setPassword(null);
        user.setVerificationTokenHash(tokenHash);
        user.setTokenExpiry(LocalDateTime.now().plusMinutes(15));
        userRepository.save(user);
        emailService.sendRegistrationEmail(normalizedEmail, token);
    }
    @Transactional
    public void completeRegistration(String token, String rawPassword) {
        validatePassword(rawPassword);
        if(!tokenService.isValidToken(token)) {
            throw new IllegalArgumentException("Invalid or expired registration link.");
        }
        String tokenHash=tokenService.hashToken(token);
        Optional<User> optionalUser=userRepository.findByVerificationTokenHash(tokenHash);
        if(optionalUser.isEmpty()) {
            throw new IllegalArgumentException("Invalid or expired registration link.");
        }
        User user=optionalUser.get();
        LocalDateTime expiry=user.getTokenExpiry();
        if(Boolean.TRUE.equals(user.getEmailVerified()) || expiry==null || !expiry.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid or expired registration link.");
        }
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setEmailVerified(true);
        user.setVerificationTokenHash(null);
        user.setTokenExpiry(null);
        userRepository.save(user);
    }
    @Transactional
    public void requestPasswordReset(String email) {
        String normalizedEmail=email.trim().toLowerCase(Locale.ROOT);
        Optional<User> optionalUser=userRepository.findByEmail(normalizedEmail);
        if(optionalUser.isEmpty()) {
            return;
        }
        User user=optionalUser.get();
        if(!Boolean.TRUE.equals(user.getEmailVerified())) {
            return;
        }
        String token=tokenService.generateToken();
        String tokenHash=tokenService.hashToken(token);
        user.setPasswordResetTokenHash(tokenHash);
        user.setPasswordResetTokenExpiry(LocalDateTime.now().plusMinutes(15));
        userRepository.save(user);
        emailService.sendPasswordResetEmail(normalizedEmail, token);
    }
    @Transactional
    public void resetPassword(String token, String newPassword) {
        validatePassword(newPassword);
        if(!tokenService.isValidToken(token)) {
            throw new IllegalArgumentException("Invalid or expired password reset link.");
        }
        String tokenHash=tokenService.hashToken(token);
        Optional<User> optionalUser=userRepository.findByPasswordResetTokenHash(tokenHash);
        if(optionalUser.isEmpty()) {
            throw new IllegalArgumentException("Invalid or expired password reset link.");
        }
        User user=optionalUser.get();
        LocalDateTime expiry=user.getPasswordResetTokenExpiry();
        if(!Boolean.TRUE.equals(user.getEmailVerified()) || expiry==null || !expiry.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid or expired password reset link.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetTokenHash(null);
        user.setPasswordResetTokenExpiry(null);
        userRepository.save(user);
    }
    private void validatePassword(String password) {
        if(password==null || password.length()<8 || password.length()>72) {
            throw new IllegalArgumentException("Password must contain between 8 and 72 characters.");
        }
        if(!password.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$")) {
            throw new IllegalArgumentException("Password must include an uppercase letter, lowercase letter, number and special character.");
        }
    }
}