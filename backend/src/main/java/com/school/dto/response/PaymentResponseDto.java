package com.school.dto.response;

import com.school.enums.PaymentMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponseDto {
    private Long id;
    private Long studentFeeId;
    private String studentName;
    private String admissionNumber;
    private String className;
    private String feeName;
    private LocalDateTime paymentDate;
    private BigDecimal amount;
    private PaymentMode paymentMode;
    private String transactionId;
    private String receiptNumber;
    private String remarks;
    private String createdByName;
}
