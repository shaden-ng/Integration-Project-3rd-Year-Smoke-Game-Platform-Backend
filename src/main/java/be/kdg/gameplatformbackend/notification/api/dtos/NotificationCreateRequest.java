package be.kdg.gameplatformbackend.notification.api.dtos;

import be.kdg.gameplatformbackend.notification.domain.NotificationType;
import java.util.UUID;

public record NotificationCreateRequest(
        String title,
        String description,
        NotificationType type
) {
}
