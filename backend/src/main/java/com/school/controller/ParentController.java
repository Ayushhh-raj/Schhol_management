package com.school.controller;

import com.school.dto.request.ParentRequest;
import com.school.dto.response.ApiResponse;
import com.school.dto.response.ParentResponse;
import com.school.dto.response.PageResponse;
import com.school.dto.response.StudentResponse;
import com.school.entity.User;
import com.school.enums.RoleType;
import com.school.exception.ForbiddenException;
import com.school.repository.UserRepository;
import com.school.service.ParentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/parents")
@RequiredArgsConstructor
public class ParentController {

    private final ParentService parentService;
    private final UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ParentResponse>> createParent(@Valid @RequestBody ParentRequest request) {
        ParentResponse response = parentService.createParent(request);
        return new ResponseEntity<>(ApiResponse.success("Parent created successfully", response), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ParentResponse>> updateParent(@PathVariable Long id, @Valid @RequestBody ParentRequest request) {
        ParentResponse response = parentService.updateParent(id, request);
        return ResponseEntity.ok(ApiResponse.success("Parent updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteParent(@PathVariable Long id) {
        parentService.deleteParent(id);
        return ResponseEntity.ok(ApiResponse.success("Parent deleted successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PARENT')")
    public ResponseEntity<ApiResponse<ParentResponse>> getParentById(@PathVariable Long id) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ForbiddenException("Invalid authentication user context."));

        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleType.ROLE_ADMIN);

        if (!isAdmin) {
            ParentResponse self = parentService.getParentByUserId(currentUser.getId());
            if (!self.getId().equals(id)) {
                throw new ForbiddenException("Access Denied: Parents can only view their own profile.");
            }
        }

        ParentResponse response = parentService.getParentById(id);
        return ResponseEntity.ok(ApiResponse.success("Parent retrieved successfully", response));
    }

    @GetMapping("/profile")
    @PreAuthorize("hasAnyRole('PARENT')")
    public ResponseEntity<ApiResponse<ParentResponse>> getSelfProfile() {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ForbiddenException("Invalid authentication user context."));
        ParentResponse response = parentService.getParentByUserId(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<ApiResponse<PageResponse<ParentResponse>>> getAllParents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fatherName") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search
    ) {
        PageResponse<ParentResponse> response = parentService.getAllParents(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success("Parents retrieved successfully", response));
    }

    @PostMapping("/{parentId}/students/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ParentResponse>> linkStudent(
            @PathVariable Long parentId,
            @PathVariable Long studentId
    ) {
        ParentResponse response = parentService.linkStudentToParent(parentId, studentId);
        return ResponseEntity.ok(ApiResponse.success("Student linked successfully", response));
    }

    @DeleteMapping("/{parentId}/students/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ParentResponse>> unlinkStudent(
            @PathVariable Long parentId,
            @PathVariable Long studentId
    ) {
        ParentResponse response = parentService.unlinkStudent(parentId, studentId);
        return ResponseEntity.ok(ApiResponse.success("Student unlinked successfully", response));
    }

    @GetMapping("/{parentId}/children")
    @PreAuthorize("hasAnyRole('ADMIN', 'PARENT')")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getChildren(@PathVariable Long parentId) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ForbiddenException("Invalid authentication user context."));

        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleType.ROLE_ADMIN);

        if (!isAdmin) {
            ParentResponse self = parentService.getParentByUserId(currentUser.getId());
            if (!self.getId().equals(parentId)) {
                throw new ForbiddenException("Access Denied: Parents can only view their own children list.");
            }
        }

        List<StudentResponse> response = parentService.getChildrenOfParent(parentId);
        return ResponseEntity.ok(ApiResponse.success("Children profiles retrieved successfully", response));
    }
}
