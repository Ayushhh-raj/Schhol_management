package com.school.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarksRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Exam schedule ID is required")
    private Long examScheduleId;

    @NotNull(message = "Obtained marks is required")
    @DecimalMin(value = "0.0", message = "Obtained marks cannot be negative")
    private BigDecimal obtainedMarks;

    private String remarks;
    
    private String attendance; // PRESENT, ABSENT
}
