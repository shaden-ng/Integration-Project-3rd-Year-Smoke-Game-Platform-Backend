package be.kdg.gameplatformbackend.achievement.api.dto;

import be.kdg.gameplatformbackend.achievement.domain.PlayerAchievement;

import java.time.LocalDateTime;
import java.util.UUID;

public record PlayerAchievementResponse(
        UUID id,
        UUID playerId,
        UUID achievementId,
        String achievementName,
        String achievementDescription,
        String iconUrl,
        int pointsReward,
        LocalDateTime unlockedAt
) {
    public static PlayerAchievementResponse from(PlayerAchievement playerAchievement, AchievementDto achievement) {
        return new PlayerAchievementResponse(
                playerAchievement.getId().id(),
                playerAchievement.getPlayerId().id(),
                playerAchievement.getAchievementId().id(),
                achievement.name(),
                achievement.description(),
                achievement.iconUrl(),
                achievement.pointsReward(),
                playerAchievement.getUnlockedAt()
        );
    }
}