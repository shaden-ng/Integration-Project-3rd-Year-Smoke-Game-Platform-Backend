package be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.events;

import java.time.LocalDateTime;
import java.util.UUID;

public record GameFinishedEvent(
        UUID eventId,
        LocalDateTime timestamp,
        UUID lobbyId,
        UUID catalogGameId,
        UUID gameInstanceId,
        UUID winnerId,
        String gameEndResult
) implements GameEvent {
    @Override
    public GameEventType eventType() {
        return GameEventType.GAME_FINISHED;
    }
}