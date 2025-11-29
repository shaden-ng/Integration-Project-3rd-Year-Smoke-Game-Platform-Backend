package be.kdg.gameplatformbackend.shared.infrastructure.messaging.events;

import java.time.LocalDateTime;
import java.util.UUID;
//TODO maybe do remove a game from the platform (if even needed)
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