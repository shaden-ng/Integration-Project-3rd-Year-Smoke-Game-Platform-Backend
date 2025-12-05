package be.kdg.gameplatformbackend.notification.infrastructure.notification;

import be.kdg.gameplatformbackend.notification.domain.Notification;
import be.kdg.gameplatformbackend.notification.domain.NotificationId;
import be.kdg.gameplatformbackend.notification.domain.NotificationRepository;
import be.kdg.gameplatformbackend.notification.infrastructure.notification.jpa.*;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class DbNotificationRepository implements NotificationRepository {
    private final JpaNotificationRepository jpaRepository;

    public DbNotificationRepository(JpaNotificationRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Notification addNotification(Notification notification) {
        JpaNotificationEntity entity = JpaNotificationEntity.fromDomain(notification);
        jpaRepository.save(entity);
        return notification;
    }

    @Override
    public Optional<Notification> getNotificationById(NotificationId notificationId) {
        return jpaRepository.findById(notificationId.id())
                .map(JpaNotificationEntity::toDomain);
    }

    @Override
    public Notification saveNotification(Notification notification) {
        JpaNotificationEntity entity = JpaNotificationEntity.fromDomain(notification);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public List<Notification> findByRecipientId(UUID recipientId) {
        return jpaRepository.findByRecipientId(recipientId)
                .stream()
                .map(JpaNotificationEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Notification> findUnreadByRecipientId(UUID recipientId) {
        return jpaRepository.findByRecipientIdAndIsReadFalse(recipientId)
                .stream()
                .map(JpaNotificationEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteNotification(NotificationId notificationId) {
        jpaRepository.deleteById(notificationId.id());
    }
}