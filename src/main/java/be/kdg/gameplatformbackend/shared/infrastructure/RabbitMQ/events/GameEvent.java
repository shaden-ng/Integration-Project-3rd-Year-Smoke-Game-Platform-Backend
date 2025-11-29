package be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.events;

import java.time.LocalDateTime;
import java.util.UUID;

public interface GameEvent {
    UUID eventId();
    LocalDateTime timestamp();
    GameEventType eventType();
}