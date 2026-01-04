package be.kdg.gameplatformbackend.achievement.infrastructure.achievement;

import be.kdg.gameplatformbackend.achievement.domain.Achievement;
import be.kdg.gameplatformbackend.achievement.domain.AchievementId;
import be.kdg.gameplatformbackend.achievement.domain.AchievementRepository;
import be.kdg.gameplatformbackend.achievement.infrastructure.achievement.jpa.JpaAchievementEntity;
import be.kdg.gameplatformbackend.achievement.infrastructure.achievement.jpa.JpaAchievementRepository;
import be.kdg.gameplatformbackend.games.*;
import be.kdg.gameplatformbackend.games.domain.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbAchievementRepository implements AchievementRepository {
    private final JpaAchievementRepository jpaRepository;

    public DbAchievementRepository(JpaAchievementRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Achievement addAchievement(Achievement achievement) {
        JpaAchievementEntity entity = JpaAchievementEntity.fromDomain(achievement);
        jpaRepository.save(entity);
        return achievement;
    }

    @Override
    public Optional<Achievement> getAchievementById(AchievementId achievementId) {
        return jpaRepository.findById(achievementId.id())
                .map(JpaAchievementEntity::toDomain);
    }

    @Override
    public List<Achievement> getAchievementsByGameId(GameId gameId) {
        return jpaRepository.findByGameId(gameId.id()).stream()
                .map(JpaAchievementEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Achievement> findAll() {
        return jpaRepository.findAll().stream()
                .map(JpaAchievementEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Achievement> findByGameIdAndDescription(GameId gameId, String description) {
        return jpaRepository
                .findByGameIdAndDescriptionIgnoreCase(gameId.id(), description)
                .map(JpaAchievementEntity::toDomain);
    }
}