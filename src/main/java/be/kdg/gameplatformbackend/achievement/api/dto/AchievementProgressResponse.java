package be.kdg.gameplatformbackend.achievement.api.dto;

import java.util.UUID;

public record AchievementProgressResponse(
        UUID achievementId,
        String achievementName,
        int currentProgress,
        int targetProgress,
        double progressPercentage
) {}
