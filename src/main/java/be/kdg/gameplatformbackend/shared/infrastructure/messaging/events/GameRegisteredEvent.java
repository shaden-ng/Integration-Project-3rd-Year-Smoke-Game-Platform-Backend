package be.kdg.gameplatformbackend.shared.infrastructure.messaging.events;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
//TODO
public record GameRegisteredEvent(
    UUID eventId,
    LocalDateTime timestamp,
    UUID gameId,
    String gameName,
    String gameDescription,
    BigDecimal price,
    String gameServiceUrl,
    int minPlayers,
    int maxPlayers

) implements GameEvent {

    @Override
    public GameEventType eventType() {
        return GameEventType.GAME_REGISTERED;
    }
}