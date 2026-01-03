package be.kdg.gameplatformbackend.games.infrastructure.messaging.events;

import java.time.LocalDateTime;
import java.util.UUID;

public interface GameEvent {
    UUID eventId();
    LocalDateTime timestamp();
    GameEventType eventType();
}