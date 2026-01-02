package be.kdg.gameplatformbackend.achievement.api.dto;

import be.kdg.gameplatformbackend.games.*;

import java.util.*;

public record CreateAchievementRequest(
        String name,
        UUID gameId,
        String description,
        String iconUrl,
        int pointsReward
) {}