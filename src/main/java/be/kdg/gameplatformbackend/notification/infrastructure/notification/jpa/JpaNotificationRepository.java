package be.kdg.gameplatformbackend.notification.infrastructure.notification.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface JpaNotificationRepository extends JpaRepository<JpaNotificationEntity, UUID> {
    List<JpaNotificationEntity> findByRecipientId(UUID recipientId);
    List<JpaNotificationEntity> findByRecipientIdAndIsReadFalse(UUID recipientId);
}