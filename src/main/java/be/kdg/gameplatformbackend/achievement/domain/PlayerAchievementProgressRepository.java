package be.kdg.gameplatformbackend.achievement.domain;

import be.kdg.gameplatformbackend.account.PlayerId;

import java.util.List;
import java.util.Optional;

public interface PlayerAchievementProgressRepository {
    PlayerAchievementProgress save(PlayerAchievementProgress progress);
    Optional<PlayerAchievementProgress> findByPlayerIdAndAchievementId(PlayerId playerId, AchievementId achievementId);
    List<PlayerAchievementProgress> findByPlayerId(PlayerId playerId);
    void delete(PlayerAchievementProgress progress);
}
