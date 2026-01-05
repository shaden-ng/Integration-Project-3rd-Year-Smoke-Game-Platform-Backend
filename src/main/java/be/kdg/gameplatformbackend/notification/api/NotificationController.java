package be.kdg.gameplatformbackend.notification.api;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.notification.api.dtos.*;
import be.kdg.gameplatformbackend.notification.application.NotificationService;
import be.kdg.gameplatformbackend.notification.domain.Notification;
import be.kdg.gameplatformbackend.notification.domain.NotificationId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/players/{playerId}/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications(
            @PathVariable UUID playerId) {
        List<Notification> notifications = notificationService.getPlayerNotifications(playerId);
        List<NotificationResponse> responses = notifications.stream()
                .map(NotificationResponse::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/unread")
    public ResponseEntity<List<NotificationResponse>> getUnreadNotifications(
            @PathVariable UUID playerId) {
        List<Notification> notifications = notificationService.getUnreadNotifications(playerId);
        List<NotificationResponse> responses = notifications.stream()
                .map(NotificationResponse::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(
            @PathVariable UUID playerId,
            @RequestBody NotificationCreateRequest request
    ) {
        Notification notification = notificationService.createNotification(
                playerId,
                request.title(),
                request.description(),
                request.type(),
                UUID.fromString(request.senderId())
        );

        NotificationResponse response = NotificationResponse.mapToResponse(notification);

        return ResponseEntity.status(201).body(response);
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable UUID playerId,
            @PathVariable UUID notificationId) {
        Notification notification = notificationService.markAsRead(new NotificationId(notificationId));
        return ResponseEntity.ok(NotificationResponse.mapToResponse(notification));
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable UUID playerId,
            @PathVariable UUID notificationId) {
        notificationService.deleteNotification(new NotificationId(notificationId));
        return ResponseEntity.noContent().build();
    }
}