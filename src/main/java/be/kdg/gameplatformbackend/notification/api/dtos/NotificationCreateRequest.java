package be.kdg.gameplatformbackend.notification.api.dtos;

import be.kdg.gameplatformbackend.notification.domain.NotificationType;

public record NotificationCreateRequest(
        String title,
        String description,
        NotificationType type,
        String senderId
) {
}
