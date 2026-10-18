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
public class TeacherAttendanceResponse {
    private Long id;
    private Long teacherId;
    private String teacherName;
    private String employeeId;
    private LocalDate date;
    private AttendanceStatus status;
    private String remarks;
    private Long markedById;
    private String markedByName;
}
