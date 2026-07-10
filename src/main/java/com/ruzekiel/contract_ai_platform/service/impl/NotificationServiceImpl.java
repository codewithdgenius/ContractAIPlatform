package com.ruzekiel.contract_ai_platform.service.impl;

import com.ruzekiel.contract_ai_platform.entity.Notification;
import com.ruzekiel.contract_ai_platform.entity.Notification.NotificationStatus;
import com.ruzekiel.contract_ai_platform.entity.User;
import com.ruzekiel.contract_ai_platform.repository.NotificationRepository;
import com.ruzekiel.contract_ai_platform.repository.UserRepository;
import com.ruzekiel.contract_ai_platform.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service implementation for Notification management
 */
@Slf4j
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
            if (retryCount < 3) {
                notification.setRetryAttempts(retryCount + 1);
                notification.setStatus(NotificationStatus.PENDING);
                notificationRepository.save(notification);
            }
        }
    }

    // Dispatcher: runs every 60 seconds, processes all PENDING notifications
    @Scheduled(fixedDelay = 60000)
    public void dispatchPendingNotifications() {
        List<Notification> pending = notificationRepository.findByStatus(NotificationStatus.PENDING);
        for (Notification n : pending) {
            try {
                if ("EMAIL".equals(n.getNotificationType())) {
                    dispatchEmail(n);
                } else if ("SMS".equals(n.getNotificationType())) {
                    dispatchSms(n);
                } else {
                    // IN_APP / PUSH — mark sent immediately
                    n.setStatus(NotificationStatus.SENT);
                    n.setSentAt(LocalDateTime.now());
                }
                notificationRepository.save(n);
            } catch (Exception e) {
                log.error("Failed to dispatch notification id={}: {}", n.getId(), e.getMessage(), e);
                n.setRetryAttempts(n.getRetryAttempts() + 1);
                n.setStatus(n.getRetryAttempts() >= 3 ? NotificationStatus.FAILED : NotificationStatus.PENDING);
                n.setFailureReason(e.getMessage());
                notificationRepository.save(n);
            }
        }
    }

    private void dispatchEmail(Notification n) {
        // AWS SES integration point — wire in SesClient here when ready
        // For now, simulate successful send with a log
        log.info("[EMAIL] To={} Subject='{}'", n.getRecipientEmail(), n.getSubject());
        n.setStatus(NotificationStatus.SENT);
        n.setSentAt(LocalDateTime.now());
    }

    private void dispatchSms(Notification n) {
        // AWS SNS / SMS gateway integration point
        log.info("[SMS] To={} Message='{}'", n.getRecipientPhone(), n.getMessage());
        n.setStatus(NotificationStatus.SENT);
        n.setSentAt(LocalDateTime.now());
    }

}