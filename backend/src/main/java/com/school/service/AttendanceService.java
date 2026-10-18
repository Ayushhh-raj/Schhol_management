package com.school.service;

import com.school.dto.request.AttendanceRequest;
import com.school.dto.request.BulkAttendanceRequest;
import com.school.dto.request.TeacherAttendanceRequest;
import com.school.dto.response.AttendancePercentageResponse;
import com.school.dto.response.AttendanceResponse;
import com.school.dto.response.TeacherAttendanceResponse;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    AttendanceResponse markStudentAttendance(AttendanceRequest request, String currentUsername);
    List<AttendanceResponse> markBulkStudentAttendance(BulkAttendanceRequest request, String currentUsername);
    List<AttendanceResponse> getStudentAttendanceReport(Long studentId, LocalDate startDate, LocalDate endDate);
    List<AttendanceResponse> getSectionAttendance(Long classId, Long sectionId, LocalDate date);
    AttendancePercentageResponse getStudentAttendancePercentage(Long studentId);
    
    // Teacher Attendance
    TeacherAttendanceResponse markTeacherAttendance(TeacherAttendanceRequest request, String currentUsername);
    List<TeacherAttendanceResponse> getTeacherAttendanceReport(Long teacherId, LocalDate startDate, LocalDate endDate);
}
