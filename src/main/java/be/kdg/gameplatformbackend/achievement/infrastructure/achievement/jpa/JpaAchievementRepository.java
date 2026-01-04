package be.kdg.gameplatformbackend.achievement.infrastructure.achievement.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaAchievementRepository extends JpaRepository<JpaAchievementEntity, UUID> {
    List<JpaAchievementEntity> findByGameId(UUID gameId);

    Optional<JpaAchievementEntity> findByGameIdAndDescriptionIgnoreCase(UUID gameId, String description);
}