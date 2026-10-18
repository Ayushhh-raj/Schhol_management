package com.school.repository;

import com.school.entity.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
    Optional<OtpVerification> findTopByUserUsernameAndUsedFalseOrderByCreatedAtDesc(String username);

    @org.springframework.transaction.annotation.Transactional
    void deleteByUserId(Long userId);
}
