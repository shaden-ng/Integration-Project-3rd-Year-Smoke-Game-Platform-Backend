package be.kdg.gameplatformbackend.games.infrastructure.messaging.events;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record GameRegisteredEvent(
        UUID eventId,
        LocalDateTime timestamp,
        UUID catalogGameId,
        String gameName,
        String gameDescription,
        BigDecimal price,
        String gameServiceUrl,
        int minPlayers,
        int maxPlayers,
        String bannerImage,
        String displayImage,
        String[] screenshots,
        String[] requirements,
        String[] features,
        String developer,
        LocalDateTime releaseDate

) implements GameEvent {
    @Override
    public GameEventType eventType() {
        return GameEventType.GAME_REGISTERED;
    }
}