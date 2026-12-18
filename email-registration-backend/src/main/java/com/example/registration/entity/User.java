package com.example.registration.entity;
import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
@Entity
@Table(name="users")
public class User {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false,unique=true)
    private String email;
    private String password;
    @Column(nullable=false)
    private Boolean emailVerified=false;
    @Column(length=64)
    private String verificationTokenHash;
    private LocalDateTime tokenExpiry;
    @Column(length=64)
    private String passwordResetTokenHash;
    private LocalDateTime passwordResetTokenExpiry;
    @Column(nullable=false,updatable=false)
    private LocalDateTime createdAt;
    public User(){}
    @PrePersist
    protected void onCreate() {
        createdAt=LocalDateTime.now();
        if (emailVerified==null) {
            emailVerified=false;
        }
    }
    public Long getId() {
        return id;
    }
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
    public Boolean getEmailVerified() {
        return emailVerified;
    }
    public void setEmailVerified(Boolean emailVerified) {
        this.emailVerified=emailVerified;
    }
    public String getVerificationTokenHash() {
        return verificationTokenHash;
    }
    public void setVerificationTokenHash(String verificationTokenHash) {
        this.verificationTokenHash=verificationTokenHash;
    }
    public LocalDateTime getTokenExpiry() {
        return tokenExpiry;
    }
    public void setTokenExpiry(LocalDateTime tokenExpiry) {
        this.tokenExpiry=tokenExpiry;
    }
    public String getPasswordResetTokenHash() {
        return passwordResetTokenHash;
    }
    public void setPasswordResetTokenHash(String passwordResetTokenHash) {
        this.passwordResetTokenHash=passwordResetTokenHash;
    }
    public LocalDateTime getPasswordResetTokenExpiry() {
        return passwordResetTokenExpiry;
    }
    public void setPasswordResetTokenExpiry(LocalDateTime passwordResetTokenExpiry) {
        this.passwordResetTokenExpiry=passwordResetTokenExpiry;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt=createdAt;
    }
}