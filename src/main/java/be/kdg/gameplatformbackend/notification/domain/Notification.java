package be.kdg.gameplatformbackend.notification.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jmolecules.ddd.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@AllArgsConstructor
public class Notification {
    private final NotificationId id;
    private final UUID recipientId;
    private final String title;
    private final String description;
    private final NotificationType type;
    private final LocalDateTime createdAt;
    private boolean isRead;

    public void markAsRead() {
        this.isRead = true;
    }
}