package be.kdg.gameplatformbackend.achievement.api.dto;

public record CreateAchievementRequest(
        String name,
        String description,
        String iconUrl,
        int pointsReward
) {}