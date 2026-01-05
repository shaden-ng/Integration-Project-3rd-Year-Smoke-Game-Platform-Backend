package be.kdg.gameplatformbackend.notification.api.dtos;

import be.kdg.gameplatformbackend.notification.domain.Notification;
import be.kdg.gameplatformbackend.notification.domain.NotificationType;
import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        UUID recipientId,
        UUID senderId,
        String title,
        String description,
        NotificationType type,
        LocalDateTime createdAt,
        boolean isRead
) {
    public static NotificationResponse mapToResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId().id(),
                notification.getRecipientId(),
                notification.getSenderId(),
                notification.getTitle(),
                notification.getDescription(),
                notification.getType(),
                notification.getCreatedAt(),
                notification.isRead()
        );
    }
}