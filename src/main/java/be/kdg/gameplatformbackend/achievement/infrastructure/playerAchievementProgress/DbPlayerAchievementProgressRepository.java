package be.kdg.gameplatformbackend.achievement.infrastructure.playerAchievementProgress;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.achievement.domain.*;
import be.kdg.gameplatformbackend.achievement.infrastructure.playerAchievementProgress.jpa.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbPlayerAchievementProgressRepository implements PlayerAchievementProgressRepository {
    private final JpaPlayerAchievementProgressRepository jpaRepository;

    public DbPlayerAchievementProgressRepository(JpaPlayerAchievementProgressRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public PlayerAchievementProgress save(PlayerAchievementProgress progress) {
        JpaPlayerAchievementProgressEntity entity = JpaPlayerAchievementProgressEntity.fromDomain(progress);
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<PlayerAchievementProgress> findByPlayerIdAndAchievementId(PlayerId playerId, AchievementId achievementId) {
        return jpaRepository.findByPlayerIdAndAchievementId(playerId.id(), achievementId.id())
                .map(JpaPlayerAchievementProgressEntity::toDomain);
    }

    @Override
    public List<PlayerAchievementProgress> findByPlayerId(PlayerId playerId) {
        return jpaRepository.findByPlayerId(playerId.id()).stream()
                .map(JpaPlayerAchievementProgressEntity::toDomain)
                .toList();
    }

    @Override
    public void delete(PlayerAchievementProgress progress) {
        jpaRepository.deleteById(progress.getId().id());
    }
}
