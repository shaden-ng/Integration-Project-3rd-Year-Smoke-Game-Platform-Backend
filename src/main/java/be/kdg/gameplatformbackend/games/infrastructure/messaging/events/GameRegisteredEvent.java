package be.kdg.gameplatformbackend.games.infrastructure.messaging.events;

import be.kdg.gameplatformbackend.achievement.api.dto.AchievementRegistrationDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record GameRegisteredEvent(
        UUID eventId,
        LocalDateTime timestamp,
        UUID gameId,
        String name,
        String description,
        BigDecimal price,
        String frontendUrl,
        int minPlayers,
        int maxPlayers,
        String iconUrl,
        String[] screenshots,
        List<AchievementRegistrationDto> achievements
)  implements GameEvent {
    @Override
    public GameEventType eventType() {
        return GameEventType.GAME_REGISTERED;
    }
}