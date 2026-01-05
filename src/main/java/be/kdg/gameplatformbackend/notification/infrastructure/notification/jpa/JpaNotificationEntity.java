package be.kdg.gameplatformbackend.notification.infrastructure.notification.jpa;

import be.kdg.gameplatformbackend.notification.domain.Notification;
import be.kdg.gameplatformbackend.notification.domain.NotificationId;
import be.kdg.gameplatformbackend.notification.domain.NotificationType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications")
@Getter
@AllArgsConstructor
public class JpaNotificationEntity {
    @Id
    private UUID id;
    private UUID recipientId;

    @Column(nullable = true)
    private UUID senderId;
    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private NotificationType type;

    private LocalDateTime createdAt;
    private boolean isRead;

    protected JpaNotificationEntity() {}

    public static JpaNotificationEntity fromDomain(Notification notification) {
        return new JpaNotificationEntity(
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

    public Notification toDomain() {
        return new Notification(
                new NotificationId(id),
                recipientId,
                senderId,
                title,
                description,
                type,
                createdAt,
                isRead
        );
    }
}
