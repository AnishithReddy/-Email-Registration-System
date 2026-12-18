package com.example.registration.service;
import java.time.LocalDateTime;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.registration.repository.UserRepository;
@Service
public class ExpiredRegistrationCleanupService {
    private final UserRepository userRepository;
    public ExpiredRegistrationCleanupService(UserRepository userRepository) {
        this.userRepository=userRepository;
    }
    @Scheduled(fixedRate=60000)
    @Transactional
    public void deleteExpiredRegistrations() {
        long deletedCount=userRepository.deleteByEmailVerifiedFalseAndTokenExpiryLessThanEqual(LocalDateTime.now());
        if (deletedCount>0) {
            System.out.println("Expired registrations deleted: "+deletedCount);
        }
    }
}