package com.example.registration.service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.stereotype.Service;
@Service
public class VerificationTokenService {
    private final SecureRandom secureRandom=new SecureRandom();
    public String generateToken() {
        byte[] randomBytes=new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }
    public boolean isValidToken(String token) {
        return token!=null && token.matches("[A-Za-z0-9_-]{43}");
    }
    public String hashToken(String token) {
        if (!isValidToken(token)) {
            throw new IllegalArgumentException("Invalid token.");
        }
        try {
            MessageDigest digest=MessageDigest.getInstance("SHA-256");
            byte[] hashBytes=digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }
}