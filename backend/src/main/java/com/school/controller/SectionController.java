package com.school.controller;

import com.school.dto.request.SectionRequest;
import com.school.dto.response.ApiResponse;
import com.school.dto.response.SectionResponse;
import com.school.service.SectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sections")
@RequiredArgsConstructor
public class SectionController {

    private final SectionService sectionService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SectionResponse>> createSection(@Valid @RequestBody SectionRequest request) {
        SectionResponse response = sectionService.createSection(request);
        return new ResponseEntity<>(ApiResponse.success("Section created successfully", response), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SectionResponse>> updateSection(@PathVariable Long id, @Valid @RequestBody SectionRequest request) {
        SectionResponse response = sectionService.updateSection(id, request);
        return ResponseEntity.ok(ApiResponse.success("Section updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSection(@PathVariable Long id) {
        sectionService.deleteSection(id);
        return ResponseEntity.ok(ApiResponse.success("Section deleted successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<SectionResponse>> getSectionById(@PathVariable Long id) {
        SectionResponse response = sectionService.getSectionById(id);
        return ResponseEntity.ok(ApiResponse.success("Section retrieved successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<SectionResponse>>> getAllSections() {
        List<SectionResponse> response = sectionService.getAllSections();
        return ResponseEntity.ok(ApiResponse.success("All sections retrieved successfully", response));
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<SectionResponse>>> getSectionsByClass(@PathVariable Long classId) {
        List<SectionResponse> response = sectionService.getSectionsByClassId(classId);
        return ResponseEntity.ok(ApiResponse.success("Sections retrieved successfully for class", response));
    }
}
