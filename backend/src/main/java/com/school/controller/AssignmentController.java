package com.school.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.dto.request.AssignmentRequest;
import com.school.dto.response.ApiResponse;
import com.school.dto.response.AssignmentResponse;
import com.school.dto.response.ParentResponse;
import com.school.dto.response.StudentResponse;
import com.school.entity.User;
import com.school.enums.RoleType;
import com.school.exception.BadRequestException;
import com.school.exception.ForbiddenException;
import com.school.repository.UserRepository;
import com.school.service.AssignmentService;
import com.school.service.ParentService;
import com.school.service.StudentService;
import com.school.service.TeacherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/assignments")
@RequiredArgsConstructor
@Slf4j
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final StudentService studentService;
    private final ParentService parentService;
    private final TeacherService teacherService;
    private final UserRepository userRepository;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<AssignmentResponse>> createAssignment(
            @RequestPart("assignment") String assignmentJson,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        AssignmentRequest request = parseRequestJson(assignmentJson);

        // Enforce teacher checks: teachers can only create assignments with their own teacherId
        validateTeacherRequestMatch(request, currentUsername);

        AssignmentResponse response = assignmentService.createAssignment(request, file);
        return new ResponseEntity<>(ApiResponse.success("Assignment created successfully", response), HttpStatus.CREATED);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<AssignmentResponse>> updateAssignment(
            @PathVariable Long id,
            @RequestPart("assignment") String assignmentJson,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        assignmentService.validateTeacherAccess(id, currentUsername);
        
        AssignmentRequest request = parseRequestJson(assignmentJson);
        validateTeacherRequestMatch(request, currentUsername);

        AssignmentResponse response = assignmentService.updateAssignment(id, request, file);
        return ResponseEntity.ok(ApiResponse.success("Assignment updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<Void>> deleteAssignment(@PathVariable Long id) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        assignmentService.validateTeacherAccess(id, currentUsername);
        
        assignmentService.deleteAssignment(id);
        return ResponseEntity.ok(ApiResponse.success("Assignment deleted successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<AssignmentResponse>> getAssignmentById(@PathVariable Long id) {
        AssignmentResponse response = assignmentService.getAssignmentById(id);
        validateClassSectionAccess(response.getClassId(), response.getSectionId());
        return ResponseEntity.ok(ApiResponse.success("Assignment retrieved successfully", response));
    }

    @GetMapping("/class/{classId}/section/{sectionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getSectionAssignments(
            @PathVariable Long classId,
            @PathVariable Long sectionId
    ) {
        validateClassSectionAccess(classId, sectionId);
        List<AssignmentResponse> response = assignmentService.getAssignmentsByClassAndSection(classId, sectionId);
        return ResponseEntity.ok(ApiResponse.success("Assignments retrieved successfully", response));
    }

    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getTeacherAssignments(@PathVariable Long teacherId) {
        // Safe check for teacher self profile
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ForbiddenException("Invalid authentication user context."));

        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleType.ROLE_ADMIN);

        if (!isAdmin) {
            Long selfTeacherId = teacherService.getTeacherByUserId(currentUser.getId()).getId();
            if (!selfTeacherId.equals(teacherId)) {
                throw new ForbiddenException("Access Denied: Teachers can only view their own assignments.");
            }
        }

        List<AssignmentResponse> response = assignmentService.getAssignmentsByTeacher(teacherId);
        return ResponseEntity.ok(ApiResponse.success("Teacher assignments retrieved successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> getAllAssignments() {
        List<AssignmentResponse> response = assignmentService.getAllAssignments();
        return ResponseEntity.ok(ApiResponse.success("All assignments retrieved successfully", response));
    }

    private AssignmentRequest parseRequestJson(String json) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.findAndRegisterModules(); // Handle LocalDate serialization
            return mapper.readValue(json, AssignmentRequest.class);
        } catch (IOException e) {
            log.error("Failed to parse assignment JSON payload", e);
            throw new BadRequestException("Invalid request JSON: " + e.getMessage());
        }
    }

    private void validateTeacherRequestMatch(AssignmentRequest request, String currentUsername) {
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ForbiddenException("Invalid user session context"));

        boolean isTeacher = user.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleType.ROLE_TEACHER);

        if (isTeacher) {
            Long selfTeacherId = teacherService.getTeacherByUserId(user.getId()).getId();
            if (!selfTeacherId.equals(request.getTeacherId())) {
                throw new ForbiddenException("Access Denied: Teachers cannot assign tasks using another teacher's profile ID.");
            }
        }
    }

    private void validateClassSectionAccess(Long classId, Long sectionId) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ForbiddenException("Invalid authentication user context."));

        boolean isAdminOrTeacher = currentUser.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleType.ROLE_ADMIN || r.getName() == RoleType.ROLE_TEACHER);

        if (!isAdminOrTeacher) {
            boolean isStudent = currentUser.getRoles().stream().anyMatch(r -> r.getName() == RoleType.ROLE_STUDENT);
            if (isStudent) {
                StudentResponse student = studentService.getStudentByUserId(currentUser.getId());
                if (!student.getClassId().equals(classId) || !student.getSectionId().equals(sectionId)) {
                    throw new ForbiddenException("Access Denied: You do not belong to this class or section.");
                }
            } else { // Parent
                ParentResponse parent = parentService.getParentByUserId(currentUser.getId());
                boolean hasAccess = parent.getChildren().stream()
                        .map(child -> studentService.getStudentById(child.getId()))
                        .anyMatch(s -> s.getClassId().equals(classId) && s.getSectionId().equals(sectionId));

                if (!hasAccess) {
                    throw new ForbiddenException("Access Denied: None of your linked children belong to this class or section.");
                }
            }
        }
    }
}
