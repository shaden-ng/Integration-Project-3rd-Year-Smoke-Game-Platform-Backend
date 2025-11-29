package be.kdg.gameplatformbackend.shared.infrastructure.messaging.events;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record GameStartedEvent(
    UUID eventId,
    LocalDateTime timestamp,
    UUID lobbyId,
    UUID gameId,
    UUID gameInstanceId,
    List<UUID> playerIds
) implements GameEvent {

    @Override
    public GameEventType eventType() {
        return GameEventType.GAME_STARTED;
    }
}