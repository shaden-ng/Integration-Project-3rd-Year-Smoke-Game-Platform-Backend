package be.kdg.gameplatformbackend.achievement;

import java.time.LocalDateTime;
import java.util.UUID;

public record AchievementAcquiredDto(
        UUID id,
        UUID playerId,
        UUID achievementId,
        LocalDateTime unlockedAt
) {
}
