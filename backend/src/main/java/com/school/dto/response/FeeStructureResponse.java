package com.school.dto.response;

import com.school.enums.FeeCategory;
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
public class FeeStructureResponse {
    private Long id;
    private String feeName;
    private FeeCategory feeCategory;
    private BigDecimal amount;
    private LocalDate dueDate;
    private Long classId;
    private String className;
    private String academicYear;
}
