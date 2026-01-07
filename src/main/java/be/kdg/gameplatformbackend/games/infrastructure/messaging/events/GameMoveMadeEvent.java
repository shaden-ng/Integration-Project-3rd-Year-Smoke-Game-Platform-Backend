package be.kdg.gameplatformbackend.games.infrastructure.messaging.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record GameMoveMadeEvent(
    UUID eventId,
    LocalDateTime timestamp,
    UUID lobbyId,
    UUID catalogGameId,
    UUID gameInstanceId,
    UUID playerId,
    int moveNumber,
    String moveData,
    String gameState
) implements GameEvent {

    @Override
    public GameEventType eventType() {
        return GameEventType.GAME_MOVE_MADE;
    }
}
