package com.school.repository;

import com.school.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByStudentFeeStudentId(Long studentId);
    List<Payment> findByStudentFeeId(Long studentFeeId);
    boolean existsByReceiptNumber(String receiptNumber);
    boolean existsByTransactionId(String transactionId);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.paymentDate >= :start")
    BigDecimal sumFeeCollectionSince(@Param("start") LocalDateTime start);
}
