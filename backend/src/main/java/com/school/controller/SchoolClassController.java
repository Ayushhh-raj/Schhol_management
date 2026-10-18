package com.school.controller;

import com.school.dto.request.ClassRequest;
import com.school.dto.response.ApiResponse;
import com.school.dto.response.ClassResponse;
import com.school.dto.response.PageResponse;
import com.school.dto.response.SubjectResponse;
import com.school.service.SchoolClassService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/classes")
@RequiredArgsConstructor
public class SchoolClassController {

    private final SchoolClassService schoolClassService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ClassResponse>> createClass(@Valid @RequestBody ClassRequest request) {
        ClassResponse response = schoolClassService.createClass(request);
        return new ResponseEntity<>(ApiResponse.success("Class created successfully", response), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ClassResponse>> updateClass(@PathVariable Long id, @Valid @RequestBody ClassRequest request) {
        ClassResponse response = schoolClassService.updateClass(id, request);
        return ResponseEntity.ok(ApiResponse.success("Class updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteClass(@PathVariable Long id) {
        schoolClassService.deleteClass(id);
        return ResponseEntity.ok(ApiResponse.success("Class deleted successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<ClassResponse>> getClassById(@PathVariable Long id) {
        ClassResponse response = schoolClassService.getClassById(id);
        return ResponseEntity.ok(ApiResponse.success("Class retrieved successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<PageResponse<ClassResponse>>> getAllClasses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search
    ) {
        PageResponse<ClassResponse> response = schoolClassService.getAllClasses(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success("Classes retrieved successfully", response));
    }

    @PostMapping("/{classId}/subjects")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ClassResponse>> assignSubjects(
            @PathVariable Long classId,
            @RequestBody List<Long> subjectIds
    ) {
        ClassResponse response = schoolClassService.assignSubjectsToClass(classId, subjectIds);
        return ResponseEntity.ok(ApiResponse.success("Subjects assigned to class successfully", response));
    }

    @GetMapping("/{classId}/subjects")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<SubjectResponse>>> getClassSubjects(@PathVariable Long classId) {
        List<SubjectResponse> response = schoolClassService.getClassSubjects(classId);
        return ResponseEntity.ok(ApiResponse.success("Class subjects retrieved successfully", response));
    }
}
