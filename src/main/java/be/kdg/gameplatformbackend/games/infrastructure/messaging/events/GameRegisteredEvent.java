package be.kdg.gameplatformbackend.games.infrastructure.messaging.events;

import be.kdg.gameplatformbackend.achievement.AchievementRegistrationDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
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
        LocalDateTime releaseDate,
        boolean isDirectUrl,
        List<AchievementRegistrationDto> achievements

) implements GameEvent {
    @Override
    public GameEventType eventType() {
        return GameEventType.GAME_REGISTERED;
    }
}