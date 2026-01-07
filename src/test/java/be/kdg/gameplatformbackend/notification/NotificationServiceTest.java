package be.kdg.gameplatformbackend.notification;

import be.kdg.gameplatformbackend.notification.application.*;
import be.kdg.gameplatformbackend.notification.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private UUID recipientId;
    private NotificationId notificationId;
    private Notification testNotification;

    @BeforeEach
    void setUp() {
        recipientId = UUID.randomUUID();
        notificationId = new NotificationId(UUID.randomUUID());
        testNotification = new Notification(
                notificationId,
                recipientId,
                "Test Title",
                "Test Description",
                NotificationType.NEW_ACHIEVEMENT,
                LocalDateTime.now(),
                false
        );
    }

    @Test
    void createNotification_ShouldCreateAndReturnNotification() {
        // Arrange
        String title = "Achievement Unlocked";
        String description = "You completed level 1";
        NotificationType type = NotificationType.NEW_ACHIEVEMENT;

        when(notificationRepository.addNotification(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Notification result = notificationService.createNotification(recipientId, title, description, type, null);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getRecipientId()).isEqualTo(recipientId);
        assertThat(result.getTitle()).isEqualTo(title);
        assertThat(result.getDescription()).isEqualTo(description);
        assertThat(result.getType()).isEqualTo(type);
        assertThat(result.isRead()).isFalse();
        assertThat(result.getCreatedAt()).isNotNull();

        verify(notificationRepository).addNotification(any(Notification.class));
    }

    @Test
    void getPlayerNotifications_ShouldReturnAllNotificationsForPlayer() {
        // Arrange
        Notification notification2 = new Notification(
                new NotificationId(UUID.randomUUID()),
                recipientId,
                "Title 2",
                "Description 2",
                NotificationType.TURN_CHANGE,
                LocalDateTime.now(),
                true
        );
        List<Notification> expectedNotifications = Arrays.asList(testNotification, notification2);

        when(notificationRepository.findByRecipientId(recipientId))
                .thenReturn(expectedNotifications);

        // Act
        List<Notification> result = notificationService.getPlayerNotifications(recipientId);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).containsExactlyElementsOf(expectedNotifications);
        verify(notificationRepository).findByRecipientId(recipientId);
    }

    @Test
    void getPlayerNotifications_ShouldReturnEmptyListWhenNoNotifications() {
        // Arrange
        when(notificationRepository.findByRecipientId(recipientId))
                .thenReturn(List.of());

        // Act
        List<Notification> result = notificationService.getPlayerNotifications(recipientId);

        // Assert
        assertThat(result).isEmpty();
        verify(notificationRepository).findByRecipientId(recipientId);
    }

    @Test
    void getUnreadNotifications_ShouldReturnOnlyUnreadNotifications() {
        // Arrange
        Notification unreadNotification = new Notification(
                new NotificationId(UUID.randomUUID()),
                recipientId,
                "Unread Title",
                "Unread Description",
                NotificationType.FRIEND_REQUEST_ACCEPTED,
                LocalDateTime.now(),
                false
        );
        List<Notification> expectedNotifications = List.of(unreadNotification);

        when(notificationRepository.findUnreadByRecipientId(recipientId))
                .thenReturn(expectedNotifications);

        // Act
        List<Notification> result = notificationService.getUnreadNotifications(recipientId);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().isRead()).isFalse();
        verify(notificationRepository).findUnreadByRecipientId(recipientId);
    }

    @Test
    void markAsRead_ShouldMarkNotificationAsReadAndReturnIt() {
        // Arrange
        when(notificationRepository.getNotificationById(notificationId))
                .thenReturn(Optional.of(testNotification));
        when(notificationRepository.saveNotification(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Notification result = notificationService.markAsRead(notificationId);

        // Assert
        assertThat(result.isRead()).isTrue();
        verify(notificationRepository).getNotificationById(notificationId);
        verify(notificationRepository).saveNotification(testNotification);
    }

    @Test
    void markAsRead_ShouldThrowException_WhenNotificationNotFound() {
        // Arrange
        when(notificationRepository.getNotificationById(notificationId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> notificationService.markAsRead(notificationId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Notification not found");

        verify(notificationRepository).getNotificationById(notificationId);
        verify(notificationRepository, never()).saveNotification(any());
    }

    @Test
    void deleteNotification_ShouldCallRepositoryDelete() {
        // Arrange
        doNothing().when(notificationRepository).deleteNotification(notificationId);

        // Act
        notificationService.deleteNotification(notificationId);

        // Assert
        verify(notificationRepository).deleteNotification(notificationId);
    }

    @Test
    void createNotification_ShouldGenerateUniqueId() {
        // Arrange
        when(notificationRepository.addNotification(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Notification notification1 = notificationService.createNotification(
                recipientId, "Title 1", "Desc 1", NotificationType.NEW_ACHIEVEMENT, null);
        Notification notification2 = notificationService.createNotification(
                recipientId, "Title 2", "Desc 2", NotificationType.TURN_CHANGE, null);

        // Assert
        assertThat(notification1.getId()).isNotEqualTo(notification2.getId());
    }

    @Test
    void createNotification_ShouldSetCreatedAtToCurrentTime() {
        // Arrange
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        when(notificationRepository.addNotification(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Notification result = notificationService.createNotification(
                recipientId, "Title", "Description", NotificationType.PURCHASE_CONFIRMATION, null);
        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        // Assert
        assertThat(result.getCreatedAt()).isAfter(before);
        assertThat(result.getCreatedAt()).isBefore(after);
    }

    @Test
    void createNotification_WithAllNotificationTypes_ShouldWork() {
        // Arrange
        when(notificationRepository.addNotification(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        for (NotificationType type : NotificationType.values()) {
            Notification notification = notificationService.createNotification(
                    recipientId, "Title", "Description", type, null);
            assertThat(notification.getType()).isEqualTo(type);
        }
        //Assert
        verify(notificationRepository, times(NotificationType.values().length))
                .addNotification(any(Notification.class));
    }
}