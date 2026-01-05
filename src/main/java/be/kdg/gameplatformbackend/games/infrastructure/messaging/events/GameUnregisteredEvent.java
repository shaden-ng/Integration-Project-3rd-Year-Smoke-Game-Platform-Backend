package be.kdg.gameplatformbackend.games.infrastructure.messaging.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record GameUnregisteredEvent(
    UUID eventId,
    LocalDateTime timestamp,
    UUID gameId
) implements GameEvent {

    @Override
    public GameEventType eventType() {
        return GameEventType.GAME_UNREGISTERED;
    }
}