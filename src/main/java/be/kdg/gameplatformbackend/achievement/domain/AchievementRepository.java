package be.kdg.gameplatformbackend.achievement.domain;

import java.util.List;
import java.util.Optional;

public interface AchievementRepository {
    Achievement addAchievement(Achievement achievement);
    Optional<Achievement> getAchievementById(AchievementId achievementId);
    List<Achievement> findAll();
}