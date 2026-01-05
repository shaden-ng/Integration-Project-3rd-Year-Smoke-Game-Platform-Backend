package be.kdg.gameplatformbackend.notification.application;

import be.kdg.gameplatformbackend.notification.domain.Notification;
import be.kdg.gameplatformbackend.notification.domain.NotificationId;
import be.kdg.gameplatformbackend.notification.domain.NotificationRepository;
import be.kdg.gameplatformbackend.notification.domain.NotificationType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification createNotification(UUID recipientId, String title, String description, NotificationType type, UUID senderId) {
        Notification notification = new Notification(
                new NotificationId(UUID.randomUUID()),
                recipientId,
                senderId,
                title,
                description,
                type,
                LocalDateTime.now(),
                false
        );
        return notificationRepository.addNotification(notification);
    }

    private Notification getAndValidateNotification(UUID playerId, NotificationId notificationId) {
        Notification notification = notificationRepository.getNotificationById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + notificationId));

        if (!notification.getRecipientId().equals(playerId)) {
            throw new IllegalArgumentException("Access Denied: Player " + playerId + " is not the recipient of notification " + notificationId.id());
        }
        return notification;
    }

    @Transactional(readOnly = true)
    public List<Notification> getPlayerNotifications(UUID playerId) {
        return notificationRepository.findByRecipientId(playerId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(UUID playerId) {
        return notificationRepository.findUnreadByRecipientId(playerId);
    }

    public Notification markAsRead(NotificationId notificationId) {
        Notification notification = notificationRepository.getNotificationById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + notificationId));
        notification.markAsRead();
        return notificationRepository.saveNotification(notification);
    }

    public void deleteNotification(NotificationId notificationId) {
        notificationRepository.deleteNotification(notificationId);
    }
}