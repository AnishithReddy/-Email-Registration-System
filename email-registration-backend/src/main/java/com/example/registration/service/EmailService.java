package com.example.registration.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
@Service
public class EmailService {
    private final JavaMailSender mailSender;
    @Value("${spring.mail.username}")
    private String senderEmail;
    @Value("${app.frontend-url}")
    private String frontendUrl;
    public EmailService(JavaMailSender mailSender) {
        this.mailSender=mailSender;
    }
    private String buildPasswordPageLink(String mode, String token) {
        return UriComponentsBuilder.fromUriString(frontendUrl).path("/password-creation").queryParam("mode", mode).queryParam("token", token).build().encode().toUriString();
    }
    public void sendRegistrationEmail(String recipient, String token) {
        String registrationLink=buildPasswordPageLink("register", token);
        SimpleMailMessage message=new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(recipient);
        message.setSubject("Complete Your Registration");
        message.setText("Hello,\n\n"+"You requested to create an account.\n\n"+"Click the link below to verify your email address "+"and create your password:\n\n"+registrationLink+"\n\n"+"This link expires in 15 minutes and can only be used once.\n\n"+"If you did not request this registration, you can ignore this email.");
        mailSender.send(message);
    }
    public void sendPasswordResetEmail(String recipient, String token) {
        String resetLink=buildPasswordPageLink("reset",token);
        SimpleMailMessage message=new SimpleMailMessage();
        message.setFrom(senderEmail);
        message.setTo(recipient);
        message.setSubject("Reset Your Password");
        message.setText("Hello,\n\n"+"We received a request to reset your password.\n\n"+"Click the link below to create a new password:\n\n"+resetLink+"\n\n"+"This link expires in 15 minutes and can only be used once.\n\n"+"If you did not request a password reset, you can ignore this email.");
        mailSender.send(message);
    }
}