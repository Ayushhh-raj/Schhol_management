package com.school.controller;

import com.school.dto.request.AttendanceRequest;
import com.school.dto.request.BulkAttendanceRequest;
import com.school.dto.request.TeacherAttendanceRequest;
import com.school.dto.response.ApiResponse;
import com.school.dto.response.AttendancePercentageResponse;
import com.school.dto.response.AttendanceResponse;
import com.school.dto.response.TeacherAttendanceResponse;
import com.school.entity.User;
import com.school.enums.RoleType;
import com.school.exception.ForbiddenException;
import com.school.repository.UserRepository;
import com.school.service.AttendanceService;
import com.school.service.ParentService;
import com.school.service.StudentService;
import com.school.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final StudentService studentService;
    private final ParentService parentService;
    private final TeacherService teacherService;
    private final UserRepository userRepository;

    @PostMapping("/student")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> markStudentAttendance(@Valid @RequestBody AttendanceRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        AttendanceResponse response = attendanceService.markStudentAttendance(request, currentUsername);
        return ResponseEntity.ok(ApiResponse.success("Attendance marked successfully", response));
    }

    @PostMapping("/student/bulk")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> markBulkStudentAttendance(@Valid @RequestBody BulkAttendanceRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        List<AttendanceResponse> response = attendanceService.markBulkStudentAttendance(request, currentUsername);
        return ResponseEntity.ok(ApiResponse.success("Bulk attendance marked successfully", response));
    }

    @GetMapping("/student/{studentId}/percentage")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<AttendancePercentageResponse>> getStudentAttendancePercentage(@PathVariable Long studentId) {
        validateAccessToStudentData(studentId);
        AttendancePercentageResponse response = attendanceService.getStudentAttendancePercentage(studentId);
        return ResponseEntity.ok(ApiResponse.success("Attendance statistics retrieved", response));
    }

    @GetMapping("/student/{studentId}/report")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getStudentAttendanceReport(
            @PathVariable Long studentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        validateAccessToStudentData(studentId);
        List<AttendanceResponse> response = attendanceService.getStudentAttendanceReport(studentId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Attendance report retrieved successfully", response));
    }

    @GetMapping("/student/class/{classId}/section/{sectionId}/date/{date}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getSectionAttendance(
            @PathVariable Long classId,
            @PathVariable Long sectionId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        List<AttendanceResponse> response = attendanceService.getSectionAttendance(classId, sectionId, date);
        return ResponseEntity.ok(ApiResponse.success("Section attendance retrieved successfully", response));
    }

    @PostMapping("/teacher")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TeacherAttendanceResponse>> markTeacherAttendance(@Valid @RequestBody TeacherAttendanceRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        TeacherAttendanceResponse response = attendanceService.markTeacherAttendance(request, currentUsername);
        return ResponseEntity.ok(ApiResponse.success("Teacher attendance marked successfully", response));
    }

    @GetMapping("/teacher/{teacherId}/report")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<TeacherAttendanceResponse>>> getTeacherAttendanceReport(
            @PathVariable Long teacherId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ForbiddenException("Invalid authentication user context."));

        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleType.ROLE_ADMIN);

        if (!isAdmin) {
            // Verify they are looking at their own profile ID
            // Safe mapping is fetching teacher by userId
            Long selfTeacherId = teacherService.getTeacherByUserId(currentUser.getId()).getId();
            if (!selfTeacherId.equals(teacherId)) {
                throw new ForbiddenException("Access Denied: Teachers can only view their own attendance reports.");
            }
        }

        List<TeacherAttendanceResponse> response = attendanceService.getTeacherAttendanceReport(teacherId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Teacher attendance report retrieved successfully", response));
    }

    private void validateAccessToStudentData(Long studentId) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ForbiddenException("Invalid authentication user context."));

        boolean isAdminOrTeacher = currentUser.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleType.ROLE_ADMIN || r.getName() == RoleType.ROLE_TEACHER);

        if (!isAdminOrTeacher) {
            boolean isStudent = currentUser.getRoles().stream().anyMatch(r -> r.getName() == RoleType.ROLE_STUDENT);
            if (isStudent) {
                Long selfStudentId = studentService.getStudentByUserId(currentUser.getId()).getId();
                if (!selfStudentId.equals(studentId)) {
                    throw new ForbiddenException("Access Denied: Students can only view their own attendance statistics.");
                }
            } else { // Parent check
                parentService.validateParentAccessToStudent(currentUser.getId(), studentId);
            }
        }
    }
}
