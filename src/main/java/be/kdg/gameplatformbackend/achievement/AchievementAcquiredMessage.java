package be.kdg.gameplatformbackend.achievement;

import java.time.LocalDateTime;
import java.util.UUID;

public record AchievementAcquiredMessage(
        UUID playerId,
        UUID gameId,
        String achievementDescription,
        LocalDateTime unlockedAt

) {
}
