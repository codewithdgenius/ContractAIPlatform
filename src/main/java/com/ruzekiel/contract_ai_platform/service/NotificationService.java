package com.ruzekiel.contract_ai_platform.service;

import com.ruzekiel.contract_ai_platform.entity.Notification;
import com.ruzekiel.contract_ai_platform.entity.Notification.NotificationStatus;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Notification management
 */
public interface NotificationService {
    Notification sendNotification(Notification notification);
    Notification sendEmail(Long userId, String subject, String message);
    Notification sendSms(Long userId, String phoneNumber, String message);
    Optional<Notification> getNotificationById(Long id);
    List<Notification> getNotificationsByUserId(Long userId);
    List<Notification> getUnreadNotifications(Long userId);
    List<Notification> getFailedNotifications();
    List<Notification> getAllNotifications();
    Notification markAsRead(Long notificationId);
    Notification markAsSent(Long notificationId);
    void retryFailedNotifications();
}

