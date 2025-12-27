package be.kdg.gameplatformbackend.achievement.api.dto;

import java.util.UUID;

public record UnlockAchievementRequest(
        UUID achievementId
) {}