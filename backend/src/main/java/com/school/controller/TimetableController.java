package com.school.controller;

import com.school.dto.request.TimetableRequest;
import com.school.dto.response.ApiResponse;
import com.school.dto.response.TimetableResponse;
import com.school.service.TimetableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/timetable")
@RequiredArgsConstructor
public class TimetableController {

    private final TimetableService timetableService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TimetableResponse>> createTimetable(@Valid @RequestBody TimetableRequest request) {
        TimetableResponse response = timetableService.createTimetable(request);
        return new ResponseEntity<>(ApiResponse.success("Timetable entry created successfully", response), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TimetableResponse>> updateTimetable(@PathVariable Long id, @Valid @RequestBody TimetableRequest request) {
        TimetableResponse response = timetableService.updateTimetable(id, request);
        return ResponseEntity.ok(ApiResponse.success("Timetable entry updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteTimetable(@PathVariable Long id) {
        timetableService.deleteTimetable(id);
        return ResponseEntity.ok(ApiResponse.success("Timetable entry deleted successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<TimetableResponse>> getTimetableById(@PathVariable Long id) {
        TimetableResponse response = timetableService.getTimetableById(id);
        return ResponseEntity.ok(ApiResponse.success("Timetable entry retrieved successfully", response));
    }

    @GetMapping("/class/{classId}/section/{sectionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<TimetableResponse>>> getTimetableByClassAndSection(
            @PathVariable Long classId,
            @PathVariable Long sectionId
    ) {
        List<TimetableResponse> response = timetableService.getTimetableByClassAndSection(classId, sectionId);
        return ResponseEntity.ok(ApiResponse.success("Timetable retrieved successfully for class & section", response));
    }

    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<TimetableResponse>>> getTimetableByTeacher(@PathVariable Long teacherId) {
        List<TimetableResponse> response = timetableService.getTimetableByTeacher(teacherId);
        return ResponseEntity.ok(ApiResponse.success("Timetable retrieved successfully for teacher", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<TimetableResponse>>> getAllTimetable() {
        List<TimetableResponse> response = timetableService.getAllTimetable();
        return ResponseEntity.ok(ApiResponse.success("All timetable entries retrieved successfully", response));
    }
}
