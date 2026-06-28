package com.ruzekiel.contract_ai_platform.repository;

import com.ruzekiel.contract_ai_platform.entity.Notification;
import com.ruzekiel.contract_ai_platform.entity.Notification.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository for Notification entity
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientId(Long recipientId);
    List<Notification> findByStatus(NotificationStatus status);
    List<Notification> findByRecipientIdAndStatus(Long recipientId, NotificationStatus status);
    List<Notification> findByNotificationType(String notificationType);
}

