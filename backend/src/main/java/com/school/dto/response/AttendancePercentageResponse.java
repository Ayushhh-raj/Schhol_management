package com.school.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendancePercentageResponse {
    private Long studentId;
    private String studentName;
    private long totalDays;
    private long presentDays;
    private double attendancePercentage;
}
