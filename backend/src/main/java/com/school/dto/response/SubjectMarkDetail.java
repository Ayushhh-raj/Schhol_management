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
public class SubjectMarkDetail {
    private Long subjectId;
    private String subjectName;
    private Integer maxMarks;
    private Integer passingMarks;
    private BigDecimal obtainedMarks;
    private String grade;
    private String passStatus;
}
