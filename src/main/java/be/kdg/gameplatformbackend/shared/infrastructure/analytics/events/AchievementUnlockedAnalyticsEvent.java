package be.kdg.gameplatformbackend.shared.infrastructure.analytics.events;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Analytics event for achievement unlocks.
 */
public record AchievementUnlockedAnalyticsEvent(
        UUID eventId,
        String eventType,
        LocalDateTime timestamp,
        String source,
        UUID playerId,
        UUID achievementId,
        String achievementName,
        UUID gameId,
        String gameName,
        int points,
        int totalPlayerPoints,
        double rarity
) implements AnalyticsEvent {
    
    public static AchievementUnlockedAnalyticsEvent create(
            UUID playerId,
            UUID achievementId,
            String achievementName,
            UUID gameId,
            String gameName,
            int points,
            int totalPlayerPoints,
            double rarity
    ) {
        return new AchievementUnlockedAnalyticsEvent(
                UUID.randomUUID(),
                "achievement.unlocked",
                LocalDateTime.now(),
                "game-platform-backend",
                playerId,
                achievementId,
                achievementName,
                gameId,
                gameName,
                points,
                totalPlayerPoints,
                rarity
        );
    }
}