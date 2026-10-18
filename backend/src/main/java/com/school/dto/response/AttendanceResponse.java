package com.school.dto.response;

import com.school.enums.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String admissionNumber;
    private String rollNumber;
    private LocalDate date;
    private AttendanceStatus status;
    private String remarks;
    private Long markedById;
    private String markedByName;
}
