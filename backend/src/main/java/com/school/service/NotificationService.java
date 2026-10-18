package com.school.service;

import com.school.dto.response.NotificationResponse;
import com.school.entity.User;
import com.school.enums.NotificationType;

import java.util.List;

public interface NotificationService {
    void sendNotification(User user, String title, String message, NotificationType type);
    void sendBulkNotifications(List<User> users, String title, String message, NotificationType type);
    List<NotificationResponse> getUserNotifications(String username);
    List<NotificationResponse> getUnreadNotifications(String username);
    void markAsRead(Long notificationId, String username);
    void markAllAsRead(String username);
    long getUnreadCount(String username);
}
