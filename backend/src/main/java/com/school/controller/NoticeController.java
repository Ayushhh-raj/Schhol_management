package com.school.controller;

import com.school.dto.request.NoticeRequest;
import com.school.dto.response.ApiResponse;
import com.school.dto.response.NoticeResponse;
import com.school.dto.response.PageResponse;
import com.school.service.NoticeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<NoticeResponse>> createNotice(@Valid @RequestBody NoticeRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        NoticeResponse response = noticeService.createNotice(request, currentUsername);
        return new ResponseEntity<>(ApiResponse.success("Notice created successfully", response), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<NoticeResponse>> updateNotice(@PathVariable Long id, @Valid @RequestBody NoticeRequest request) {
        NoticeResponse response = noticeService.updateNotice(id, request);
        return ResponseEntity.ok(ApiResponse.success("Notice updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteNotice(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return ResponseEntity.ok(ApiResponse.success("Notice deleted successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<NoticeResponse>> getNoticeById(@PathVariable Long id) {
        NoticeResponse response = noticeService.getNoticeById(id);
        return ResponseEntity.ok(ApiResponse.success("Notice retrieved successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<NoticeResponse>>> getAllNotices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "noticeDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String search
    ) {
        PageResponse<NoticeResponse> response = noticeService.getAllNotices(page, size, sortBy, sortDir, search);
        return ResponseEntity.ok(ApiResponse.success("Notices retrieved successfully", response));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<NoticeResponse>>> getActiveNotices() {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        List<NoticeResponse> response = noticeService.getActiveNoticesForUser(currentUsername);
        return ResponseEntity.ok(ApiResponse.success("Active notices retrieved successfully", response));
    }
}
