package com.ruzekiel.contract_ai_platform.service.impl;

import com.ruzekiel.contract_ai_platform.entity.Notification;
import com.ruzekiel.contract_ai_platform.entity.Notification.NotificationStatus;
import com.ruzekiel.contract_ai_platform.entity.User;
import com.ruzekiel.contract_ai_platform.repository.NotificationRepository;
import com.ruzekiel.contract_ai_platform.repository.UserRepository;
import com.ruzekiel.contract_ai_platform.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service implementation for Notification management
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Notification sendNotification(Notification notification) {
        if (notification.getStatus() == null) {
            notification.setStatus(NotificationStatus.PENDING);
        }
        return notificationRepository.save(notification);
    }

    @Override
    public Notification sendEmail(Long userId, String subject, String message) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException(
                        "User not found: " + userId));
        Notification notification = Notification.builder()
                .recipient(user)
                .subject(subject)
                .message(message)
                .notificationType("EMAIL")
                .status(NotificationStatus.PENDING)
                .recipientEmail(user.getEmail())
                .build();
        return notificationRepository.save(notification);
    }

    @Override
    public Notification sendSms(Long userId, String phoneNumber, String message) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new com.ruzekiel.contract_ai_platform.exception.ResourceNotFoundException(
                        "User not found: " + userId));
        Notification notification = Notification.builder()
                .recipient(user)
                .subject("SMS Notification")
                .message(message)
                .notificationType("SMS")
                .status(NotificationStatus.PENDING)
                .recipientPhone(phoneNumber)
                .build();
        return notificationRepository.save(notification);
    }

    @Override
    public Optional<Notification> getNotificationById(Long id) {
        return notificationRepository.findById(id);
    }

    @Override
    public List<Notification> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByRecipientId(userId);
    }

    @Override
    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByRecipientIdAndStatus(userId, NotificationStatus.PENDING);
    }

    @Override
    public List<Notification> getFailedNotifications() {
        return notificationRepository.findByStatus(NotificationStatus.FAILED);
    }

    @Override
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    @Override
    public Notification markAsRead(Long notificationId) {
        Optional<Notification> notification = notificationRepository.findById(notificationId);
        if (notification.isPresent()) {
            Notification n = notification.get();
            n.setStatus(NotificationStatus.READ);
            n.setReadAt(LocalDateTime.now());
            return notificationRepository.save(n);
        }
        return null;
    }

    @Override
    public Notification markAsSent(Long notificationId) {
        Optional<Notification> notification = notificationRepository.findById(notificationId);
        if (notification.isPresent()) {
            Notification n = notification.get();
            n.setStatus(NotificationStatus.SENT);
            n.setSentAt(LocalDateTime.now());
            return notificationRepository.save(n);
        }
        return null;
    }

    @Override
    public void retryFailedNotifications() {
        List<Notification> failedNotifications = getFailedNotifications();
        for (Notification notification : failedNotifications) {
            Integer retryCount = notification.getRetryAttempts();
            if (retryCount < 3) {  // Max 3 retries
                notification.setRetryAttempts(retryCount + 1);
                notification.setStatus(NotificationStatus.PENDING);
                notificationRepository.save(notification);
            }
        }
    }
}

