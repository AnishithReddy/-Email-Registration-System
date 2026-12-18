package com.example.registration.service;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.registration.dto.LoginRequest;
import com.example.registration.dto.LoginResponse;
import com.example.registration.entity.User;
import com.example.registration.repository.UserRepository;
@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public AuthService(UserRepository userRepository,PasswordEncoder passwordEncoder) {
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
    }
    @Transactional(readOnly=true)
    public LoginResponse login(LoginRequest request) {
        String normalizedEmail=request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user=userRepository.findByEmail(normalizedEmail).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"I am sorry. Looks like you are new to this site, Please register and try again."));
        if (!Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Please verify your email address and complete registration before logging in.");
        }
        if (user.getPassword()==null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"No Password entry, give a password first");
        }
        boolean passwordMatches=passwordEncoder.matches(request.getPassword(),user.getPassword());
        if (!passwordMatches) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password.");
        }
        return new LoginResponse(true,"Login successful.",user.getEmail());
    }
}