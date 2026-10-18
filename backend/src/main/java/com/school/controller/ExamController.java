package com.school.controller;

import com.school.dto.request.ExamRequest;
import com.school.dto.request.ExamScheduleRequest;
import com.school.dto.response.ApiResponse;
import com.school.dto.response.ExamResponse;
import com.school.dto.response.ExamScheduleResponse;
import com.school.dto.response.PageResponse;
import com.school.service.ExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ExamResponse>> createExam(@Valid @RequestBody ExamRequest request) {
        ExamResponse response = examService.createExam(request);
        return new ResponseEntity<>(ApiResponse.success("Exam created successfully", response), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ExamResponse>> updateExam(@PathVariable Long id, @Valid @RequestBody ExamRequest request) {
        ExamResponse response = examService.updateExam(id, request);
        return ResponseEntity.ok(ApiResponse.success("Exam updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteExam(@PathVariable Long id) {
        examService.deleteExam(id);
        return ResponseEntity.ok(ApiResponse.success("Exam deleted successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<ExamResponse>> getExamById(@PathVariable Long id) {
        ExamResponse response = examService.getExamById(id);
        return ResponseEntity.ok(ApiResponse.success("Exam retrieved successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<PageResponse<ExamResponse>>> getAllExams(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String search
    ) {
        PageResponse<ExamResponse> response = examService.getAllExams(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success("Exams retrieved successfully", response));
    }

    @PostMapping("/schedules")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ExamScheduleResponse>> createSchedule(@Valid @RequestBody ExamScheduleRequest request) {
        ExamScheduleResponse response = examService.createSchedule(request);
        return new ResponseEntity<>(ApiResponse.success("Exam schedule created successfully", response), HttpStatus.CREATED);
    }

    @PutMapping("/schedules/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ExamScheduleResponse>> updateSchedule(@PathVariable Long id, @Valid @RequestBody ExamScheduleRequest request) {
        ExamScheduleResponse response = examService.updateSchedule(id, request);
        return ResponseEntity.ok(ApiResponse.success("Exam schedule updated successfully", response));
    }

    @DeleteMapping("/schedules/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSchedule(@PathVariable Long id) {
        examService.deleteSchedule(id);
        return ResponseEntity.ok(ApiResponse.success("Exam schedule deleted successfully"));
    }

    @GetMapping("/schedules/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<ExamScheduleResponse>> getScheduleById(@PathVariable Long id) {
        ExamScheduleResponse response = examService.getScheduleById(id);
        return ResponseEntity.ok(ApiResponse.success("Exam schedule retrieved successfully", response));
    }

    @GetMapping("/{examId}/schedules")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<ExamScheduleResponse>>> getSchedulesByExam(@PathVariable Long examId) {
        List<ExamScheduleResponse> response = examService.getSchedulesByExamId(examId);
        return ResponseEntity.ok(ApiResponse.success("Exam schedules retrieved successfully", response));
    }

    @GetMapping("/{examId}/class/{classId}/schedules")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<ExamScheduleResponse>>> getSchedulesByExamAndClass(
            @PathVariable Long examId,
            @PathVariable Long classId
    ) {
        List<ExamScheduleResponse> response = examService.getSchedulesByExamIdAndClassId(examId, classId);
        return ResponseEntity.ok(ApiResponse.success("Exam schedules retrieved successfully for class", response));
    }
}
