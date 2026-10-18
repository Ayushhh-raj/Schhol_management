package com.school.dto.response;

import com.school.enums.FeeCategory;
import com.school.enums.FeeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentFeeResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private String className;
    private Long feeStructureId;
    private String feeName;
    private FeeCategory feeCategory;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal lateFee;
    private BigDecimal paidAmount;
    private BigDecimal pendingAmount;
    private LocalDate dueDate;
    private FeeStatus status;
}
