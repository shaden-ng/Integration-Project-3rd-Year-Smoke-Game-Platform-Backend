package be.kdg.gameplatformbackend.achievement.domain;

import be.kdg.gameplatformbackend.account.domain.player.PlayerId;

import java.util.List;
import java.util.Optional;

public interface PlayerAchievementRepository {
    PlayerAchievement addPlayerAchievement(PlayerAchievement playerAchievement);
    Optional<PlayerAchievement> getPlayerAchievementById(PlayerAchievementId id);
    List<PlayerAchievement> findByPlayerId(PlayerId playerId);
    boolean existsByPlayerIdAndAchievementId(PlayerId playerId, AchievementId achievementId);
}