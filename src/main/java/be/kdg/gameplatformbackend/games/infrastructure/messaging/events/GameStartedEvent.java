package be.kdg.gameplatformbackend.games.infrastructure.messaging.events;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record GameStartedEvent(
    UUID eventId,
    LocalDateTime timestamp,
    UUID lobbyId,
    UUID catalogGameId,
    UUID gameInstanceId,
    List<UUID> playerIds
) implements GameEvent {

    @Override
    public GameEventType eventType() {
        return GameEventType.GAME_STARTED;
    }
}