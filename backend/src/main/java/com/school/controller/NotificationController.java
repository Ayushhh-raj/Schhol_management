package com.school.controller;

import com.school.dto.response.ApiResponse;
import com.school.dto.response.NotificationResponse;
import com.school.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getUserNotifications() {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        List<NotificationResponse> response = notificationService.getUserNotifications(currentUsername);
        return ResponseEntity.ok(ApiResponse.success("Notifications retrieved successfully", response));
    }

    @GetMapping("/unread")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getUnreadNotifications() {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        List<NotificationResponse> response = notificationService.getUnreadNotifications(currentUsername);
        return ResponseEntity.ok(ApiResponse.success("Unread notifications retrieved successfully", response));
    }

    @GetMapping("/unread-count")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        long response = notificationService.getUnreadCount(currentUsername);
        return ResponseEntity.ok(ApiResponse.success("Unread notification count retrieved", response));
    }

    @PostMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable Long id) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        notificationService.markAsRead(id, currentUsername);
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read"));
    }

    @PostMapping("/read-all")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STUDENT', 'PARENT')")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead() {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        notificationService.markAllAsRead(currentUsername);
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read"));
    }
}
