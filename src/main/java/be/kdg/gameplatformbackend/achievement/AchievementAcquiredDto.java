package be.kdg.gameplatformbackend.achievement;

import java.time.LocalDateTime;
import java.util.UUID;

public record AchievementAcquiredDto(
        UUID playerId,
        UUID achievementId,
        LocalDateTime unlockedAt
) {
}
