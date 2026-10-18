package com.school.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExamScheduleRequest {

    @NotNull(message = "Exam ID is required")
    private Long examId;

    @NotNull(message = "Class ID is required")
    private Long classId;

    @NotNull(message = "Subject ID is required")
    private Long subjectId;

    @NotNull(message = "Exam date is required")
    private LocalDate examDate;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    @NotNull(message = "Max marks is required")
    @Min(value = 1, message = "Max marks must be positive")
    private Integer maxMarks;

    @NotNull(message = "Passing marks is required")
    @Min(value = 1, message = "Passing marks must be positive")
    private Integer passingMarks;

    private String roomNumber;
}
