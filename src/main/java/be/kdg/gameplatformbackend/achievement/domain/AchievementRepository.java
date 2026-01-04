package be.kdg.gameplatformbackend.achievement.domain;

import be.kdg.gameplatformbackend.games.*;

import java.util.List;
import java.util.Optional;

public interface AchievementRepository {
    Achievement addAchievement(Achievement achievement);
    Optional<Achievement> getAchievementById(AchievementId achievementId);
    List<Achievement> findAll();
    List<Achievement> getAchievementsByGameId(GameId gameId);
    Optional<Achievement> findByGameIdAndDescription(GameId gameId, String description);
}