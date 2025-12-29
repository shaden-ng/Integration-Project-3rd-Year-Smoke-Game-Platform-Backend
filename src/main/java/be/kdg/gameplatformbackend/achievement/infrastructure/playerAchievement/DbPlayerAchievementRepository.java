package be.kdg.gameplatformbackend.achievement.infrastructure.playerAchievement;

import be.kdg.gameplatformbackend.achievement.domain.*;
import be.kdg.gameplatformbackend.account.domain.player.PlayerId;
import be.kdg.gameplatformbackend.achievement.infrastructure.playerAchievement.jpa.JpaPlayerAchievementEntity;
import be.kdg.gameplatformbackend.achievement.infrastructure.playerAchievement.jpa.JpaPlayerAchievementRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class DbPlayerAchievementRepository implements PlayerAchievementRepository {
    private final JpaPlayerAchievementRepository jpaRepository;

    public DbPlayerAchievementRepository(JpaPlayerAchievementRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public PlayerAchievement addPlayerAchievement(PlayerAchievement playerAchievement) {
        JpaPlayerAchievementEntity entity = JpaPlayerAchievementEntity.fromDomain(playerAchievement);
        jpaRepository.save(entity);
        return playerAchievement;
    }

    @Override
    public Optional<PlayerAchievement> getPlayerAchievementById(PlayerAchievementId id) {
        return jpaRepository.findById(id.id())
                .map(JpaPlayerAchievementEntity::toDomain);
    }

    @Override
    public List<PlayerAchievement> findByPlayerId(PlayerId playerId) {
        return jpaRepository.findByPlayerId(playerId.id()).stream()
                .map(JpaPlayerAchievementEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByPlayerIdAndAchievementId(PlayerId playerId, AchievementId achievementId) {
        return jpaRepository.existsByPlayerIdAndAchievementId(playerId.id(), achievementId.id());
    }
}