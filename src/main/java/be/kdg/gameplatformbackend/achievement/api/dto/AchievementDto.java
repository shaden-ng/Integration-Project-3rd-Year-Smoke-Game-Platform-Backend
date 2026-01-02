package be.kdg.gameplatformbackend.achievement.api.dto;

import be.kdg.gameplatformbackend.achievement.domain.Achievement;

import java.util.UUID;

public record AchievementDto(
        UUID id,
        UUID gameId,
        String name,
        String description,
        String iconUrl,
        int pointsReward
) {
    public static AchievementDto from(Achievement achievement) {
        return new AchievementDto(
                achievement.getId().id(),
                achievement.getGameId().id(),
                achievement.getName(),
                achievement.getDescription(),
                achievement.getIconUrl(),
                achievement.getPointsReward()
        );
    }
}