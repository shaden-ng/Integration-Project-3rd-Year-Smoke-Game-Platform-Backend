package be.kdg.gameplatformbackend.achievement.infrastructure.achievement.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaAchievementRepository extends JpaRepository<JpaAchievementEntity, UUID> {
}