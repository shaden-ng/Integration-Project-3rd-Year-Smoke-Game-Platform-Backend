package be.kdg.gameplatformbackend.achievement.infrastructure.playerAchievementProgress.jpa;

import be.kdg.gameplatformbackend.account.PlayerId;
import be.kdg.gameplatformbackend.achievement.domain.AchievementId;
import be.kdg.gameplatformbackend.achievement.domain.PlayerAchievementProgress;
import be.kdg.gameplatformbackend.achievement.domain.PlayerAchievementProgressId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Entity
@Table(name = "player_achievement_progress")
@Getter
@AllArgsConstructor
public class JpaPlayerAchievementProgressEntity {
    @Id
    private UUID id;
    private UUID playerId;
    private UUID achievementId;
    private int currentProgress;
    private int targetProgress;

    protected JpaPlayerAchievementProgressEntity() {}

    public static JpaPlayerAchievementProgressEntity fromDomain(PlayerAchievementProgress progress) {
        return new JpaPlayerAchievementProgressEntity(
                progress.getId().id(),
                progress.getPlayerId().id(),
                progress.getAchievementId().id(),
                progress.getCurrentProgress(),
                progress.getTargetProgress()
        );
    }

    public PlayerAchievementProgress toDomain() {
        return new PlayerAchievementProgress(
                new PlayerAchievementProgressId(id),
                new PlayerId(playerId),
                new AchievementId(achievementId),
                currentProgress,
                targetProgress
        );
    }
}
