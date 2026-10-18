package com.school.controller;

import com.school.dto.request.TeacherSubjectRequest;
import com.school.dto.response.ApiResponse;
import com.school.dto.response.TeacherSubjectResponse;
import com.school.service.TeacherSubjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/teacher-subjects")
@RequiredArgsConstructor
public class TeacherSubjectController {

    private final TeacherSubjectService teacherSubjectService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TeacherSubjectResponse>> assignTeacherSubject(@Valid @RequestBody TeacherSubjectRequest request) {
        TeacherSubjectResponse response = teacherSubjectService.assignTeacherSubject(request);
        return new ResponseEntity<>(ApiResponse.success("Teacher subject assigned successfully", response), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> removeTeacherSubject(@PathVariable Long id) {
        teacherSubjectService.removeTeacherSubject(id);
        return ResponseEntity.ok(ApiResponse.success("Teacher subject assignment removed successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<TeacherSubjectResponse>> getAssignmentById(@PathVariable Long id) {
        TeacherSubjectResponse response = teacherSubjectService.getTeacherSubjectById(id);
        return ResponseEntity.ok(ApiResponse.success("Assignment retrieved successfully", response));
    }

    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<TeacherSubjectResponse>>> getTeacherAssignments(@PathVariable Long teacherId) {
        List<TeacherSubjectResponse> response = teacherSubjectService.getTeacherSubjects(teacherId);
        return ResponseEntity.ok(ApiResponse.success("Teacher assignments retrieved successfully", response));
    }

    @GetMapping("/class/{classId}/section/{sectionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<TeacherSubjectResponse>>> getSectionAssignments(
            @PathVariable Long classId,
            @PathVariable Long sectionId
    ) {
        List<TeacherSubjectResponse> response = teacherSubjectService.getSectionTeacherSubjects(classId, sectionId);
        return ResponseEntity.ok(ApiResponse.success("Section assignments retrieved successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<TeacherSubjectResponse>>> getAllAssignments() {
        List<TeacherSubjectResponse> response = teacherSubjectService.getAllAssignments();
        return ResponseEntity.ok(ApiResponse.success("All teacher assignments retrieved successfully", response));
    }
}
