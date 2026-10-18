package com.school.dto.response;

import com.school.enums.ExamStatus;
import com.school.enums.ExamType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamResponse {
    private Long id;
    private String name;
    private ExamType type;
    private LocalDate startDate;
    private LocalDate endDate;
    private String academicYear;
    private ExamStatus status;
}
