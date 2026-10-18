package com.school.controller;

import com.school.dto.request.BulkMarksRequest;
import com.school.dto.request.MarksRequest;
import com.school.dto.response.ApiResponse;
import com.school.dto.response.MarksResponse;
import com.school.entity.User;
import com.school.enums.RoleType;
import com.school.exception.ForbiddenException;
import com.school.repository.UserRepository;
import com.school.service.MarksService;
import com.school.service.ParentService;
import com.school.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/marks")
@RequiredArgsConstructor
public class MarksController {

    private final MarksService marksService;
    private final StudentService studentService;
    private final ParentService parentService;
    private final UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<MarksResponse>> enterMarks(@Valid @RequestBody MarksRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        MarksResponse response = marksService.enterMarks(request, currentUsername);
        return ResponseEntity.ok(ApiResponse.success("Marks entered successfully", response));
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<MarksResponse>>> enterBulkMarks(@Valid @RequestBody BulkMarksRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        List<MarksResponse> response = marksService.enterBulkMarks(request, currentUsername);
        return ResponseEntity.ok(ApiResponse.success("Bulk marks entered successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<MarksResponse>> updateMarks(
            @PathVariable Long id,
            @Valid @RequestBody MarksRequest request
    ) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        MarksResponse response = marksService.updateMarks(id, request, currentUsername);
        return ResponseEntity.ok(ApiResponse.success("Marks updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteMarks(@PathVariable Long id) {
        marksService.deleteMarks(id);
        return ResponseEntity.ok(ApiResponse.success("Marks entry deleted successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<MarksResponse>> getMarksById(@PathVariable Long id) {
        MarksResponse response = marksService.getMarksById(id);
        return ResponseEntity.ok(ApiResponse.success("Marks entry retrieved successfully", response));
    }

    @GetMapping("/student/{studentId}/exam/{examId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<MarksResponse>>> getStudentMarks(
            @PathVariable Long studentId,
            @PathVariable Long examId
    ) {
        validateAccessToStudentData(studentId);
        List<MarksResponse> response = marksService.getMarksByStudentAndExam(studentId, examId);
        return ResponseEntity.ok(ApiResponse.success("Student marks retrieved successfully", response));
    }

    @GetMapping("/schedule/{scheduleId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<MarksResponse>>> getScheduleMarks(@PathVariable Long scheduleId) {
        List<MarksResponse> response = marksService.getMarksByScheduleId(scheduleId);
        return ResponseEntity.ok(ApiResponse.success("Exam schedule marks retrieved successfully", response));
    }

    @GetMapping("/exam/{examId}/class/{classId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<MarksResponse>>> getClassExamMarks(
            @PathVariable Long examId,
            @PathVariable Long classId
    ) {
        List<MarksResponse> response = marksService.getClassExamMarks(examId, classId);
        return ResponseEntity.ok(ApiResponse.success("Class exam marks retrieved successfully", response));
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
                    throw new ForbiddenException("Access Denied: Students can only view their own marks.");
                }
            } else { // Parent check
                parentService.validateParentAccessToStudent(currentUser.getId(), studentId);
            }
        }
    }
}
