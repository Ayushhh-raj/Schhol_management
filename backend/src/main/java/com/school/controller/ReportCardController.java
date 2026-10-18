package com.school.controller;

import com.school.dto.request.ReportCardRequest;
import com.school.dto.response.ApiResponse;
import com.school.dto.response.ReportCardResponse;
import com.school.entity.User;
import com.school.enums.RoleType;
import com.school.exception.ForbiddenException;
import com.school.repository.UserRepository;
import com.school.service.ParentService;
import com.school.service.ReportCardService;
import com.school.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.List;

@RestController
@RequestMapping("/api/v1/report-cards")
@RequiredArgsConstructor
public class ReportCardController {

    private final ReportCardService reportCardService;
    private final StudentService studentService;
    private final ParentService parentService;
    private final UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<ReportCardResponse>> generateReportCard(@Valid @RequestBody ReportCardRequest request) {
        ReportCardResponse response = reportCardService.generateReportCard(request);
        return ResponseEntity.ok(ApiResponse.success("Report card generated successfully", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<ReportCardResponse>> getReportCardById(@PathVariable Long id) {
        ReportCardResponse response = reportCardService.getReportCardById(id);
        validateAccessToStudentData(response.getStudentId());
        return ResponseEntity.ok(ApiResponse.success("Report card retrieved successfully", response));
    }

    @GetMapping("/student/{studentId}/exam/{examId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<ReportCardResponse>> getReportCardByStudentAndExam(
            @PathVariable Long studentId,
            @PathVariable Long examId
    ) {
        validateAccessToStudentData(studentId);
        ReportCardResponse response = reportCardService.getReportCardByStudentAndExam(studentId, examId);
        return ResponseEntity.ok(ApiResponse.success("Report card retrieved successfully", response));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<ReportCardResponse>>> getReportCardsByStudent(@PathVariable Long studentId) {
        validateAccessToStudentData(studentId);
        List<ReportCardResponse> response = reportCardService.getReportCardsByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success("Student report cards retrieved successfully", response));
    }

    @GetMapping("/{id}/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<InputStreamResource> downloadReportCardPdf(@PathVariable Long id) {
        ReportCardResponse response = reportCardService.getReportCardById(id);
        validateAccessToStudentData(response.getStudentId());

        ByteArrayInputStream bis = reportCardService.generateReportCardPdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=report-card-" + response.getAdmissionNumber() + ".pdf");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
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
                    throw new ForbiddenException("Access Denied: Students can only view their own report cards.");
                }
            } else { // Parent check
                parentService.validateParentAccessToStudent(currentUser.getId(), studentId);
            }
        }
    }
}
