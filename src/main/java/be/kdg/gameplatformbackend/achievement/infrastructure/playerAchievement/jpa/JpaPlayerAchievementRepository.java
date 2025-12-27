package be.kdg.gameplatformbackend.achievement.infrastructure.playerAchievement.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaPlayerAchievementRepository extends JpaRepository<JpaPlayerAchievementEntity, UUID> {
    List<JpaPlayerAchievementEntity> findByPlayerId(UUID playerId);
    boolean existsByPlayerIdAndAchievementId(UUID playerId, UUID achievementId);
}