package com.example.registration.repository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import com.example.registration.entity.User;
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.verificationTokenHash=:tokenHash")
    Optional<User> findByVerificationTokenHash(@Param("tokenHash") String tokenHash);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.passwordResetTokenHash=:tokenHash")
    Optional<User> findByPasswordResetTokenHash(@Param("tokenHash") String tokenHash);
    long deleteByEmailVerifiedFalseAndTokenExpiryLessThanEqual(LocalDateTime expiryTime);
}