package com.school.controller;

import com.school.dto.request.FeeStructureRequest;
import com.school.dto.request.PaymentRequestDto;
import com.school.dto.request.StudentFeeAssignRequest;
import com.school.dto.response.*;
import com.school.entity.User;
import com.school.enums.RoleType;
import com.school.exception.ForbiddenException;
import com.school.repository.UserRepository;
import com.school.service.FeeService;
import com.school.service.ParentService;
import com.school.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.List;

@RestController
@RequestMapping("/api/v1/fees")
@RequiredArgsConstructor
public class FeeController {

    private final FeeService feeService;
    private final StudentService studentService;
    private final ParentService parentService;
    private final UserRepository userRepository;

    @PostMapping("/structures")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FeeStructureResponse>> createFeeStructure(@Valid @RequestBody FeeStructureRequest request) {
        FeeStructureResponse response = feeService.createFeeStructure(request);
        return new ResponseEntity<>(ApiResponse.success("Fee structure created successfully", response), HttpStatus.CREATED);
    }

    @PutMapping("/structures/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FeeStructureResponse>> updateFeeStructure(@PathVariable Long id, @Valid @RequestBody FeeStructureRequest request) {
        FeeStructureResponse response = feeService.updateFeeStructure(id, request);
        return ResponseEntity.ok(ApiResponse.success("Fee structure updated successfully", response));
    }

    @DeleteMapping("/structures/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteFeeStructure(@PathVariable Long id) {
        feeService.deleteFeeStructure(id);
        return ResponseEntity.ok(ApiResponse.success("Fee structure deleted successfully"));
    }

    @GetMapping("/structures/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<FeeStructureResponse>> getFeeStructureById(@PathVariable Long id) {
        FeeStructureResponse response = feeService.getFeeStructureById(id);
        return ResponseEntity.ok(ApiResponse.success("Fee structure retrieved successfully", response));
    }

    @GetMapping("/structures")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<PageResponse<FeeStructureResponse>>> getAllFeeStructures(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "dueDate") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search
    ) {
        PageResponse<FeeStructureResponse> response = feeService.getAllFeeStructures(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success("Fee structures retrieved successfully", response));
    }

    @PostMapping("/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StudentFeeResponse>> assignFeeToStudent(@Valid @RequestBody StudentFeeAssignRequest request) {
        StudentFeeResponse response = feeService.assignFeeToStudent(request);
        return ResponseEntity.ok(ApiResponse.success("Fee assigned to student successfully", response));
    }

    @PostMapping("/assign/class/{classId}/structure/{feeStructureId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<StudentFeeResponse>>> bulkAssignClassFee(
            @PathVariable Long classId,
            @PathVariable Long feeStructureId
    ) {
        List<StudentFeeResponse> response = feeService.bulkAssignClassFee(classId, feeStructureId);
        return ResponseEntity.ok(ApiResponse.success("Fees assigned to class students successfully", response));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<StudentFeeResponse>>> getStudentFees(@PathVariable Long studentId) {
        validateAccessToStudentData(studentId);
        List<StudentFeeResponse> response = feeService.getStudentFees(studentId);
        return ResponseEntity.ok(ApiResponse.success("Student fee invoices retrieved successfully", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<StudentFeeResponse>> getStudentFeeById(@PathVariable Long id) {
        StudentFeeResponse response = feeService.getStudentFeeById(id);
        validateAccessToStudentData(response.getStudentId());
        return ResponseEntity.ok(ApiResponse.success("Student fee details retrieved", response));
    }

    @PostMapping("/payments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PaymentResponseDto>> recordPayment(@Valid @RequestBody PaymentRequestDto request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        PaymentResponseDto response = feeService.recordPayment(request, currentUsername);
        return ResponseEntity.ok(ApiResponse.success("Payment recorded successfully", response));
    }

    @GetMapping("/payments/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<PaymentResponseDto>>> getStudentPayments(@PathVariable Long studentId) {
        validateAccessToStudentData(studentId);
        List<PaymentResponseDto> response = feeService.getStudentPayments(studentId);
        return ResponseEntity.ok(ApiResponse.success("Student payment history retrieved", response));
    }

    @GetMapping("/payments/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<PaymentResponseDto>> getPaymentById(@PathVariable Long id) {
        PaymentResponseDto response = feeService.getPaymentById(id);
        validateAccessToStudentData(response.getStudentFeeId()); // Note: this helper checks by student ID, so we will resolve by student fee ID
        StudentFeeResponse sf = feeService.getStudentFeeById(response.getStudentFeeId());
        validateAccessToStudentData(sf.getStudentId());
        return ResponseEntity.ok(ApiResponse.success("Payment transaction retrieved successfully", response));
    }

    @GetMapping("/payments/{id}/receipt")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT', 'PARENT')")
    public ResponseEntity<InputStreamResource> downloadReceiptPdf(@PathVariable Long id) {
        PaymentResponseDto response = feeService.getPaymentById(id);
        StudentFeeResponse sf = feeService.getStudentFeeById(response.getStudentFeeId());
        validateAccessToStudentData(sf.getStudentId());

        ByteArrayInputStream bis = feeService.generateReceiptPdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=receipt-" + response.getReceiptNumber() + ".pdf");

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

        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleType.ROLE_ADMIN);

        if (!isAdmin) {
            boolean isStudent = currentUser.getRoles().stream().anyMatch(r -> r.getName() == RoleType.ROLE_STUDENT);
            if (isStudent) {
                Long selfStudentId = studentService.getStudentByUserId(currentUser.getId()).getId();
                if (!selfStudentId.equals(studentId)) {
                    throw new ForbiddenException("Access Denied: Students can only view their own financial information.");
                }
            } else { // Parent check
                parentService.validateParentAccessToStudent(currentUser.getId(), studentId);
            }
        }
    }
}
