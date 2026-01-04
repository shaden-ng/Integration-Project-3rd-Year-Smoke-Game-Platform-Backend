package be.kdg.gameplatformbackend.achievement.infrastructure.playerAchievementProgress.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaPlayerAchievementProgressRepository extends JpaRepository<JpaPlayerAchievementProgressEntity, UUID> {
    Optional<JpaPlayerAchievementProgressEntity> findByPlayerIdAndAchievementId(UUID playerId, UUID achievementId);
    List<JpaPlayerAchievementProgressEntity> findByPlayerId(UUID playerId);
}
