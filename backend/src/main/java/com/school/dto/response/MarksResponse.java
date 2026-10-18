package com.school.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarksResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private String rollNumber;
    private Long examScheduleId;
    private String examName;
    private String className;
    private String subjectName;
    private Integer maxMarks;
    private Integer passingMarks;
    private BigDecimal obtainedMarks;
    private String remarks;
    private String attendance;
    private double percentage;
    private String grade;
    private String passStatus; // PASS, FAIL
    private Long gradedById;
    private String gradedByName;
}
