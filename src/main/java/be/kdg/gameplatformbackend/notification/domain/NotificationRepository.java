package be.kdg.gameplatformbackend.notification.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository {
    Notification addNotification(Notification notification);
    Optional<Notification> getNotificationById(NotificationId notificationId);
    Notification saveNotification(Notification notification);
    List<Notification> findByRecipientId(UUID recipientId);
    List<Notification> findUnreadByRecipientId(UUID recipientId);
    void deleteNotification(NotificationId notificationId);
}
