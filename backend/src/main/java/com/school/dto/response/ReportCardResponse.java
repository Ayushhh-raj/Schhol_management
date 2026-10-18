package com.school.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportCardResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private String rollNumber;
    private String className;
    private String sectionName;
    private Long examId;
    private String examName;
    private BigDecimal totalObtainedMarks;
    private BigDecimal totalMaxMarks;
    private BigDecimal percentage;
    private String grade;
    private String passStatus;
    private String principalRemarks;
    private String teacherRemarks;
    private double attendancePercentage;
    private Integer rank;
    private Double cgpa;
    private List<SubjectMarkDetail> marksDetails;
}
